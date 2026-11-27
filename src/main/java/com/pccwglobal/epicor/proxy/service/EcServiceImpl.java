package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.constant.APInvoiceGroup;
import com.pccwglobal.epicor.proxy.constant.MessageType;
import com.pccwglobal.epicor.proxy.converter.EcVoucherConverter;
import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.EcSvcClient;
import com.pccwglobal.epicor.proxy.exception.ApException;
import com.pccwglobal.epicor.proxy.jdbc.mapper.InsightECVoucherMapper;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.*;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherHeader;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class EcServiceImpl extends BaseServiceImpl implements EcService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    InsightECVoucherMapper insightECVoucherMapper;
    EcVoucherConverter ecVoucherConverter;
    EcSvcClient ecSvcClient;
    APInvGroupService apInvGroupService;
    PubsubOutboundGateway pubsubOutboundGateway;
    APInvGrpSvcClient apInvGrpSvcClient;

    public EcServiceImpl() {
    }

    @Override
    public boolean generateVoucher(String ecRefNum) {
        logger.debug("generateVoucher, ecRefNum = {}", ecRefNum);
        InsightECVoucherHeader header = insightECVoucherMapper.findByEcRefNo(ecRefNum);
        logger.debug("header = {}", header);
        Boolean hasError = false;
        if (header == null) {
            return false;
        }
        if (header.getIsHandshaked()) {
            logger.info("{} have been handshaked already", ecRefNum);
            return true;
        }

        List<InsightECVoucherDetail> details = insightECVoucherMapper.findByHeaderId(header.getId());
        logger.debug("details = {}", details);
        if (details.isEmpty()) {
            return false;
        }

        if (!epicorCompanyExists(header.getCompany())) {
            return false;
        }

        final String groupId = APInvoiceGroup.STAGING;
        final Integer vendorNum = getVendorNum(header.getCompany(), header.getVendorCode());

        EpicorECAPInvoice epicorECAPInvoice =
                ecVoucherConverter.insightEcVoucherHeaderToEpicorApInvoice(header, vendorNum, groupId);

        epicorECAPInvoice.setDetails(
                details.stream().map(insightECVoucherDetail ->
                    ecVoucherConverter.insightEcVoucherDetailToEpicorApInvoiceDetail(header, insightECVoucherDetail, vendorNum)
                ).collect(Collectors.toList()));

        logger.debug("epicorECAPInvoice = {}", epicorECAPInvoice);

        apInvGroupService.createIfNotExist(header.getCompany(), groupId);

        ecSvcClient.createApInvoice(epicorECAPInvoice);

        EpicorECAPInvoice createdApInvoice = ecSvcClient.getAPInvoiceHeader(header.getCompany(), vendorNum, ecRefNum);

        if (createdApInvoice == null) {
            logger.error("fail to create AP Invoice, ecRefNum = {}", ecRefNum);
            return false;
        }

        if (StringUtils.isBlank(createdApInvoice.getLegalNumber())) {
            logger.debug("assign legal number");
            ecSvcClient.assignLegalNumber(
                    epicorECAPInvoice.getCompany(), groupId, vendorNum, ecRefNum);
        }

        APInvoiceTableset ds = ecSvcClient.getAPInvoiceTableset(epicorECAPInvoice.getCompany(), vendorNum, ecRefNum);

        for (APInvExpTGLC apInvExpTGLC : ds.getApInvExpTGLCs()) {
            if (StringUtils.equals(apInvExpTGLC.getRelatedToFile(), "APInvExp")) {
                Optional<InsightECVoucherDetail> detailFound = details.stream().filter(detail -> detail.getSequence().equals(apInvExpTGLC.getInvoiceLine())).findFirst();
                Optional<APInvExp> expFound = ds.getApInvExp().stream().filter(
                        apInvExp -> apInvExp.getInvoiceLine().equals(apInvExpTGLC.getInvoiceLine())
                ).findFirst();
                if (detailFound.isPresent() && expFound.isPresent()) {
                    InsightECVoucherDetail detail = detailFound.get();
                    APInvExp apInvExp = expFound.get();

                    List<APInvExpTGLC> newAPInvExpTGLCs = new ArrayList<>();
                    List<APInvExp> newAPInvExps = new ArrayList<>();

                    APInvExp newAPInvExp = new APInvExp();
                    BeanUtils.copyProperties(apInvExp, newAPInvExp);
                    newAPInvExp.setRowMod("U");
                    newAPInvExp.setExpDispGLAcct(detail.getGlCode());

                    newAPInvExps.add(apInvExp);
                    newAPInvExps.add(newAPInvExp);

                    APInvExpTGLC newAPInvExpTGLC = new APInvExpTGLC();
                    BeanUtils.copyProperties(apInvExpTGLC, newAPInvExpTGLC);
                    newAPInvExpTGLC.setRowMod("U");
                    newAPInvExpTGLC.setGLAccount(StringUtils.replace(detail.getGlCode(), "-", "|"));
                    newAPInvExpTGLCs.add(apInvExpTGLC);
                    newAPInvExpTGLCs.add(newAPInvExpTGLC);

                    APInvoiceTableset ds2 = new APInvoiceTableset();
                    ds2.setApInvExp(newAPInvExps);
                    ds2.setApInvExpTGLCs(newAPInvExpTGLCs);

                    UpdateMasterRequest request = new UpdateMasterRequest();
                    request.setCGroupID(groupId);
                    request.setCTableName("APInvExp");
                    request.setDs(ds2);

                    logger.debug("update master request: {}", request);

                    try {
                        ecSvcClient.updateApInvExpTGLC(epicorECAPInvoice.getCompany(), request);
                    } catch (Exception e) {
                        hasError = true;
                        logger.warn("failed to update gl account [{}]", detail.getGlCode(), e);
                    }
                }
            }
        }

        if (!hasError) {
            APInvHed apInvHed = ecSvcClient.getAPInvHed(epicorECAPInvoice.getCompany(), vendorNum, ecRefNum);

            if (apInvHed == null) {
                logger.info("unexpected exception, created ap invoice cannot be found in epicor");
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            String autoPostingGrpFormat = insightECVoucherMapper.getAutoPostingGroupFormat();
            String grpPrefix = "EC";
            String grpFormat = "yyMMdd";
            if (StringUtils.isNotBlank(autoPostingGrpFormat)) {
                String[] formatTokens = StringUtils.split(autoPostingGrpFormat);
                if (formatTokens.length > 0 && StringUtils.isNotBlank(formatTokens[0])) {
                    grpPrefix = formatTokens[0];
                }
                if (formatTokens.length > 1 && StringUtils.isNotBlank(formatTokens[1])) {
                    grpFormat = formatTokens[1];
                }
            }
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern(grpFormat);
            final String targetGroupId = grpPrefix + dtf.format(now);

            transferInvoiceToAnotherGroup(header.getCompany(), vendorNum, ecRefNum, groupId, targetGroupId);

            insightECVoucherMapper.markAsHandshaked(apInvHed.getLegalNumber(), ecRefNum);
        }

        return true;
    }

    @Override
    public void asyncGenerateVoucher(String ecRefNum) {
        pubsubOutboundGateway.sendToPubsub(ecRefNum, MessageType.CREATE_EC_APINV, "API");
    }

    @Override
    public boolean transferInvoiceToAnotherGroup(String company, Integer vendorNum, String invoiceNum, String fromGroupId, String toGroupId) {
        List<APInvHed> APInvHeds = ecSvcClient.getListByGroupIDAndInvoiceNum(company, fromGroupId, invoiceNum);
        logger.debug("{}", APInvHeds);

        APInvHed targetAPInvHed =
                APInvHeds
                        .stream()
                        .filter(apInvoiceAPInvHed ->
                                StringUtils.equals(apInvoiceAPInvHed.getInvoiceNum(), invoiceNum) && apInvoiceAPInvHed.getVendorNum().equals(vendorNum))
                        .findFirst()
                        .orElseThrow(ApException::new);


        apInvGroupService.createIfNotExist(company, toGroupId);

        APInvHedListTableset ds = ecSvcClient.getAPInvHedTransferList(company, targetAPInvHed, fromGroupId);
        logger.debug("{}", ds);
        APInvHedTransfer targetTransfer = ds.getApInvHedTransferList().stream().filter(apInvoiceAPInvHed ->
                StringUtils.equals(apInvoiceAPInvHed.getInvoiceNum(), invoiceNum))
                .findFirst()
                .orElseThrow(ApException::new);

        targetTransfer.setSelectedForAction(true);
        targetTransfer.setRowMod("U");

        ecSvcClient.transferApInvoices(company, ds, fromGroupId, toGroupId);

        apInvGrpSvcClient.unlockAPInvGrp(company, toGroupId);

        return true;
    }

    @Autowired
    public void setInsightECVoucherMapper(InsightECVoucherMapper insightECVoucherMapper) {
        this.insightECVoucherMapper = insightECVoucherMapper;
    }

    @Autowired
    public void setEcVoucherConverter(EcVoucherConverter ecVoucherConverter) {
        this.ecVoucherConverter = ecVoucherConverter;
    }

    @Autowired
    public void setEcSvcClient(EcSvcClient ecSvcClient) {
        this.ecSvcClient = ecSvcClient;
    }

    @Autowired
    public void setApInvGroupService(APInvGroupService apInvGroupService) {
        this.apInvGroupService = apInvGroupService;
    }

    @Autowired
    public void setPubsubOutboundGateway(PubsubOutboundGateway pubsubOutboundGateway) {
        this.pubsubOutboundGateway = pubsubOutboundGateway;
    }

    @Autowired
    public void setApInvGrpSvcClient(APInvGrpSvcClient apInvGrpSvcClient) {
        this.apInvGrpSvcClient = apInvGrpSvcClient;
    }
}
