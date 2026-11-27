package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.constant.MessageType;
import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.PoSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.exception.BadRequestException;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.exception.UnauthroizedException;
import com.pccwglobal.epicor.proxy.jdbc.mapper.*;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.util.PartNumUtil;
import com.pccwglobal.epicor.proxy.util.RefNumUtil;
import com.pccwglobal.epicor.proxy.vo.common.Recipient;
import com.pccwglobal.epicor.proxy.vo.epicor.*;
import com.pccwglobal.epicor.proxy.vo.epicor.po.*;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.insight.ActionUserEmail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCostTermRequest;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestHeader;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.mail.Message;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PoServiceImpl implements PoService {

    private static Logger logger = LoggerFactory.getLogger(PoServiceImpl.class);

    PurchaseRequestMapper purchaseRequestMapper;
    PoSvcClient poSvcClient;
    RefNumUtil refNumUtil;
    PartNumUtil partNumUtil;
    VendorSvcClient vendorSvcClient;
    CompanyMapper companyMapper;
    EpicorPrPoMapper epicorPrPoMapper;
    CompanySvcClient companySvcClient;
    LocationMapper locationMapper;
    PubsubOutboundGateway pubsubOutboundGateway;
    CostItemMapper costItemMapper;
    EmailService emailService;

    CostTerminationMapper costTerminationMapper;

    private void notifyPoGenerated(Integer prId, String poNum) {
        List<ActionUserEmail> actionUserEmails = purchaseRequestMapper.getPRActionUserEmails(prId);
        if (!actionUserEmails.isEmpty()) {
            List<Recipient> recipients = actionUserEmails.stream().map(actionUserEmail ->
               new Recipient(actionUserEmail.getSequence().equals(2) ? Message.RecipientType.TO : Message.RecipientType.CC, actionUserEmail.getEmail())
            ).collect(Collectors.toList());
            if (recipients.stream().anyMatch(recipient -> recipient.getRecipientType().equals(Message.RecipientType.TO))) {
                emailService.sendPoGeneratedEmail(recipients, poNum, prId);
            } else {
                logger.warn("no recipient is found");
            }
        }
    }

    private String createPoInEpicor(InsightPurchaseRequestHeader insightPurchaseRequestHeader, String user) {
        if (insightPurchaseRequestHeader == null) {
            logger.error("failed to convert request");
            return null;
        }
        String company = companyMapper.getEpicorCompany(insightPurchaseRequestHeader.getSignedCo());
        if (StringUtils.isBlank(company)) {
            logger.error("failed by find epicor company by signed co [{}]", insightPurchaseRequestHeader.getSignedCo());
            return null;
        }

        try {
        	logger.debug("Find company, id = [{}]", company);
            EpicorCompany epicorCompany = companySvcClient.findCompany(company);
            logger.debug("found company, name = [{}]", epicorCompany.getName());
        } catch (NotFoundException | UnauthroizedException | BadRequestException exception) {
            logger.error("failed to get company", exception);
            return null;
        }

        List<EpicorVendor> vendors = vendorSvcClient.listByVendorId(company, insightPurchaseRequestHeader.getVendorCode());
        if (vendors.isEmpty()) {
            logger.error("failed by find vendor by vendor code [{}]", insightPurchaseRequestHeader.getVendorCode());
            return null;
        }

        List<InsightPurchaseRequestDetail> insightPurchaseRequestDetails = purchaseRequestMapper.getDetails(insightPurchaseRequestHeader.getId());
        if (insightPurchaseRequestDetails != null) {
        	for (InsightPurchaseRequestDetail detail : insightPurchaseRequestDetails) {
        		if (detail.getQuantity() != null && detail.getQuantity().scale() > 2)
        			detail.setQuantity(detail.getQuantity().setScale(2, BigDecimal.ROUND_UP));
        	}
        }
        if (insightPurchaseRequestDetails == null || vendors.get(0) == null || company == null) {
            logger.error("failed to convert request");
            return null;
        }

        PoRequest request = convertRequest(insightPurchaseRequestHeader, insightPurchaseRequestDetails, vendors.get(0), company);
        PoHeader header = poSvcClient.createPo(company, request);

        if (StringUtils.isNotEmpty(insightPurchaseRequestHeader.getShipToLoc())) {
            Integer locationId = locationMapper.getIdByLocation(insightPurchaseRequestHeader.getShipToLoc());
            for (InsightPurchaseRequestDetail detail : insightPurchaseRequestDetails) {
                PORel poRel = poSvcClient.getPORel(company, header.getPoNum(), detail.getLineNum(), 1);
                if (poRel != null) {
                    poRel.setWarehouseCode(Integer.toString(locationId));
                    poSvcClient.patchPORel(company, header.getPoNum(), detail.getLineNum(), 1, poRel);
                } else {
                    logger.warn("failed to get PORel, company={}, poId={}, lineNum={}, relNum={}", company, header.getPoNum(), detail.getLineNum(), 1);
                }
            }
        }

        approve(company, header.getPoNum());

        String fullPoNo = refNumUtil.getPONum(header.getPoNum());
        purchaseRequestMapper.updatePONumById(fullPoNo, insightPurchaseRequestHeader.getId());
        purchaseRequestMapper.insertEventLog(insightPurchaseRequestHeader.getId(), user, String.format("%s has been successfully created in Epicor Cloud", fullPoNo));

        return fullPoNo;
    }

    @Override
    public boolean createPo(Integer prId, String user) {
        // Get PR
        InsightPurchaseRequestHeader insightPurchaseRequestHeader = purchaseRequestMapper.getHeader(prId);
        if (!validate(insightPurchaseRequestHeader)) {
            return true;
        }

        String poNum = createPoInEpicor(insightPurchaseRequestHeader, user);
        if (StringUtils.isNotEmpty(poNum)) {
            epicorPrPoMapper.updateByPrId(poNum, true, "ap", prId);
            logger.debug("Update CostItem with create HR PO num");
            
            if ( costItemMapper != null ) {
                List<Integer> costItemIds = costItemMapper.getHRCostItemIdsByPrId(prId);
                if ( costItemIds != null ) {
                    for (Integer costItemId : costItemIds) {
                        costItemMapper.updateCostItemPoNum(costItemId, poNum, null);
                    }               	
                }            	
            }
        }
        return true;
    }

    public String createPoAndReturnPONo(InsightPurchaseRequestHeader insightPurchaseRequestHeader, String user) {
        if (validate(insightPurchaseRequestHeader)) {
            String poNum = createPoInEpicor(insightPurchaseRequestHeader, user);
            if (StringUtils.isNotEmpty(poNum)) {
                epicorPrPoMapper.updateByPrId(poNum, true, "ap", insightPurchaseRequestHeader.getId());
            }
            return poNum;
        }
        return null;
    }

    @Override
    public boolean createPoForBudgetRequest(Integer prId, Integer brId, String user) {
        InsightPurchaseRequestHeader insightPurchaseRequestHeader = purchaseRequestMapper.getHeader(prId);
        if (StringUtils.isEmpty(insightPurchaseRequestHeader.getPoNum())) {
            String poNum = createPoInEpicor(insightPurchaseRequestHeader, user);
            if (StringUtils.isNotEmpty(poNum)) {
                List<Integer> costItemIds = costItemMapper.getContinueCostItemIdsByPrId(prId);
                for (Integer costItemId : costItemIds) {
                    String serialNum = costItemMapper.getOldCostItemSerialNumByNewCostItemId(costItemId);
                    costItemMapper.updateCostItemPoNum(costItemId, poNum, serialNum);
                    costItemMapper.createCostItemCreatedByContinueBREventLog(costItemId, "Created by Continue BR:" + brId);
                }
            } else {
                logger.warn("failed to create PO num");
            }
        }
        return true;
    }

    private void approve(String company, Integer id) {
        ApprovePoRequest approvePoRequest = new ApprovePoRequest();
        approvePoRequest.setCompany(company);
        approvePoRequest.setApprovedBy("PCCW"); //TODO: set another buyer
        approvePoRequest.setApprovalStatus("A");
        approvePoRequest.setReadyToApprove(true);
        approvePoRequest.setApprovedDate(Calendar.getInstance().getTime());

        poSvcClient.approvePo(id, approvePoRequest);
    }

    private boolean validate(InsightPurchaseRequestHeader insightPurchaseRequestHeader) {
        if (insightPurchaseRequestHeader == null) {
            logger.error("PR was not found");
            return false;
        }

        if (StringUtils.isNotBlank(insightPurchaseRequestHeader.getPoNum())) {
            logger.error("PO for PR [{}] is already generated", insightPurchaseRequestHeader.getId() );
            return false;
        }

        if (insightPurchaseRequestHeader.getCurrentStep() < 4) {
            logger.error("PR [{}] status is invalid", insightPurchaseRequestHeader.getId());
            return false;
        }

        return true;
    }

    private PoRequest convertRequest(InsightPurchaseRequestHeader header, List<InsightPurchaseRequestDetail> details, EpicorVendor epicorVendor, String company) {
        Date currentDate = Calendar.getInstance().getTime();

        PoRequest request = new PoRequest();
        request.setCompany(company);
        request.setOrderDate(currentDate);
        request.setDueDate(currentDate);
        request.setShipAddress1(header.getShipToLocAddr1());
        request.setShipAddress2(header.getShipToLocAddr2());
        request.setShipAddress3(header.getShipToLocAddr3());
        request.setShipCity(header.getShipToLocCity());
        request.setShipName(header.getShipToLoc());
        request.setCurrencyCode(header.getCurrency());

        if (StringUtils.equals(header.getTermsCode(), "COD")) {
            request.setTermsCode("0");
        } else {
            request.setTermsCode(header.getTermsCode());
        }
        request.setVendorNum(epicorVendor.getVendorNum());

        request.setDetails(convertDetails(company, details));

        return request;
    }

    private List<PoDetail> convertDetails(String company, List<InsightPurchaseRequestDetail> insightDetails) {
        return insightDetails.stream()
                .sorted(Comparator.comparing(InsightPurchaseRequestDetail::getLineNum))
                .map(insightDetail -> {
            PoDetail epicorDetail = new PoDetail();
            epicorDetail.setCompany(company);
            epicorDetail.setLine(insightDetail.getLineNum());
            epicorDetail.setUnitCost(insightDetail.getUnitCost());
            epicorDetail.setDocUnitCost(insightDetail.getUnitCost());
            epicorDetail.setOurQty(insightDetail.getQuantity());
            epicorDetail.setVendorQty(insightDetail.getQuantity());
            epicorDetail.setPartNum(insightDetail.getItemCode());
            //epicorDetail.setVendorPartNum(partNumUtil.getEpicorPartNum(insightDetail.getItemCode(), insightDetail.getPartNum()));
            epicorDetail.setCommentText("Supplier Part Num : " + partNumUtil.getEpicorPartNum(insightDetail.getItemCode(), insightDetail.getPartNum()));
            epicorDetail.setDescription(insightDetail.getDescription());
            return epicorDetail;
        }).collect(Collectors.toList());
    }

    @Override
    public PoHeader fetchByPoNum(String company, String poNum) {
        return poSvcClient.getById(company, extractPoId(poNum));
    }

    @Override
    public void voidPo(String company, String poNum) {
        Integer poId = extractPoId(poNum);
        poSvcClient.close(company, poId);

        PoHeader header = poSvcClient.getById(company, poId);
        logger.debug("header void order: {}", header.getVoidOrder());
        if (!header.getVoidOrder()) {
            logger.error("failed to void order, company=[{}], poNum=[{}]", company, poNum);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "failed to void order");
        }
    }

    @Override
    public List<PoDetail> fetchDetailsByPoNum(String company, String poNum) {
        return poSvcClient.getDetailsById(company, extractPoId(poNum));
    }
    
    private Integer extractPoId(String poNum) {
        return Integer.parseInt(StringUtils.substring(poNum, 2));
    }

    @Override
    public void asyncCreatePo(Integer prId, String username) {
        pubsubOutboundGateway.sendToPubsub(Integer.toString(prId), MessageType.CREATE_PO, username);
    }

    @Override
    public boolean createCtPo(Integer ctId, String user) {
        InsightCostTermRequest request = costTerminationMapper.getHeader(ctId);

        String company = companyMapper.getEpicorCompany(request.getSignedCo());
        if (StringUtils.isBlank(company)) {
            logger.error("failed by find epicor company by signed co [{}]", request.getSignedCo());
            return false;
        }

//        try {
//            EpicorCompany epicorCompany = companySvcClient.findCompany(company);
//            logger.debug("found company, name = [{}]", epicorCompany.getName());
//        } catch (NotFoundException | UnauthroizedException | BadRequestException exception) {
//            logger.error("failed to get company", exception);
//            return false;
//        }

        List<EpicorVendor> vendors = vendorSvcClient.listByVendorId(company, request.getVendorCode());
        if (vendors.isEmpty()) {
            logger.error("failed by find vendor by vendor code [{}]", request.getVendorCode());
            return false;
        }

        PoRequest poRequest = convertRequest(request, vendors.get(0), company);
        PoHeader header = poSvcClient.createPo(company, poRequest);

        if (StringUtils.isNotEmpty(request.getShipToLoc())) {
            Integer locationId = locationMapper.getIdByLocation(request.getShipToLoc());
            PORel poRel = poSvcClient.getPORel(company, header.getPoNum(), 1, 1);
            if (poRel != null) {
                poRel.setWarehouseCode(Integer.toString(locationId));
                poSvcClient.patchPORel(company, header.getPoNum(), 1, 1, poRel);
            } else {
                logger.warn("failed to get PORel, company={}, poId={}, lineNum={}, relNum={}", company, header.getPoNum(), 1, 1);
            }
        }

        approve(company, header.getPoNum());

        String fullPoNo = refNumUtil.getPONum(header.getPoNum());
        costTerminationMapper.updatePONumById(fullPoNo, ctId);
        costTerminationMapper.insertEventLog(ctId, user, String.format("%s has been successfully created in Epicor Cloud", fullPoNo));

        return true;
    }

    private PoRequest convertRequest(InsightCostTermRequest ct, EpicorVendor epicorVendor, String company) {
        Date currentDate = Calendar.getInstance().getTime();

        PoRequest request = new PoRequest();
        request.setCompany(company);
        request.setOrderDate(currentDate);
        request.setDueDate(currentDate);
        request.setShipAddress1(ct.getShipToLocAddr1());
        request.setShipAddress2(ct.getShipToLocAddr2());
        request.setShipAddress3(ct.getShipToLocAddr3());
        request.setShipCity("");
        request.setShipName(ct.getShipToLoc());
        request.setCurrencyCode(ct.getCurrency());
        request.setTermsCode("30");
        request.setVendorNum(epicorVendor.getVendorNum());

        PoDetail epicorDetail = new PoDetail();
        epicorDetail.setCompany(company);
        epicorDetail.setLine(1);
        epicorDetail.setUnitCost(ct.getUnitCost());
        epicorDetail.setDocUnitCost(ct.getUnitCost());
        epicorDetail.setOurQty(ct.getQuantity());
        epicorDetail.setVendorQty(ct.getQuantity());
        epicorDetail.setPartNum(ct.getItemCode());

        if (StringUtils.isNotBlank(ct.getSrNum())) {
            //epicorDetail.setVendorPartNum(ct.getSrNum());
        	epicorDetail.setCommentText(ct.getSrNum());
        } else {
            //epicorDetail.setVendorPartNum(ct.getProjectNum());
        	epicorDetail.setCommentText(ct.getProjectNum());
        }
        epicorDetail.setDescription(ct.getDescription());
        request.setDetails(Collections.singletonList(epicorDetail));

        return request;
    }

    @Autowired
    public void setPurchaseRequestMapper(PurchaseRequestMapper purchaseRequestMapper) {
        this.purchaseRequestMapper = purchaseRequestMapper;
    }

    @Autowired
    public void setPoSvcClient(PoSvcClient poSvcClient) {
        this.poSvcClient = poSvcClient;
    }

    @Autowired
    public void setRefNumUtil(RefNumUtil refNumUtil) {
        this.refNumUtil = refNumUtil;
    }

    @Autowired
    public void setPartNumUtil(PartNumUtil partNumUtil) {
        this.partNumUtil = partNumUtil;
    }

    @Autowired
    public void setVendorSvcClient(VendorSvcClient vendorSvcClient) {
        this.vendorSvcClient = vendorSvcClient;
    }

    @Autowired
    public void setCompanyMapper(CompanyMapper companyMapper) {
        this.companyMapper = companyMapper;
    }

    @Autowired
    public void setEpicorPrPoMapper(EpicorPrPoMapper epicorPrPoMapper) {
        this.epicorPrPoMapper = epicorPrPoMapper;
    }

    @Autowired
    public void setCompanySvcClient(CompanySvcClient companySvcClient) {
        this.companySvcClient = companySvcClient;
    }

    @Autowired
    public void setLocationMapper(LocationMapper locationMapper) {
        this.locationMapper = locationMapper;
    }

    @Autowired
    public void setPubsubOutboundGateway(PubsubOutboundGateway pubsubOutboundGateway) {
        this.pubsubOutboundGateway = pubsubOutboundGateway;
    }

    @Autowired
    public void setEmailService(EmailService emailService) {
        this.emailService = emailService;
    }

    @Autowired
    public void setCostItemMapper(CostItemMapper costItemMapper) {
        this.costItemMapper = costItemMapper;
    }
    @Autowired
    public void setCostTerminationMapper(CostTerminationMapper costTerminationMapper) {
        this.costTerminationMapper = costTerminationMapper;
    }
}
