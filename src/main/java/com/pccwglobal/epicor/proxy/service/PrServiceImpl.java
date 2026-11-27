package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.jdbc.mapper.*;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.vo.insight.*;
import com.pccwglobal.epicor.proxy.web.controller.request.CreatePrDetailRequest;
import com.pccwglobal.epicor.proxy.web.controller.request.CreatePrHeaderRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class PrServiceImpl implements PrService {

    private static Logger logger = LoggerFactory.getLogger(PrServiceImpl.class);
    final PurchaseRequestMapper purchaseRequestMapper;
    final CostItemMapper costItemMapper;

    final LocationMapper locationMapper;

    final ExRateMapper exRateMapper;

    final PoService poService;

    final InterCoServOrderMapper interCoServOrderMapper;

    final String DEFAULT_USER = "holdco";

    final PubsubOutboundGateway pubsubOutboundGateway;

    public PrServiceImpl(PurchaseRequestMapper purchaseRequestMapper, CostItemMapper costItemMapper, LocationMapper locationMapper, ExRateMapper exRateMapper, PoService poService, InterCoServOrderMapper interCoServOrderMapper, PubsubOutboundGateway pubsubOutboundGateway) {
        this.purchaseRequestMapper = purchaseRequestMapper;
        this.costItemMapper = costItemMapper;
        this.locationMapper = locationMapper;
        this.exRateMapper = exRateMapper;
        this.poService = poService;
        this.interCoServOrderMapper = interCoServOrderMapper;
        this.pubsubOutboundGateway = pubsubOutboundGateway;
    }

    public Integer createPr(CreatePrHeaderRequest headerRequest) {
        return createPr(headerRequest, false);
    }

    @Override
    @Transactional
    public Integer createPr(CreatePrHeaderRequest headerRequest, Boolean isInterCo) {
        validate(headerRequest);
        PCReqHeader header = convertToPCReqHeader(headerRequest);

        ReqSeq reqSeq = new ReqSeq();
        purchaseRequestMapper.getNextPRID(reqSeq);
        header.setId(reqSeq.getId());

        BigDecimal totalAmt = BigDecimal.ZERO;
        BigDecimal totalAmtUsd = BigDecimal.ZERO;
        BigDecimal capexUsd = BigDecimal.ZERO;
        BigDecimal opexUsd = BigDecimal.ZERO;

        List<PCReqDetail> details = new ArrayList<>();
        for (CreatePrDetailRequest detailRequest : headerRequest.getDetails()) {
            details.add(convertToPCReqDetail(detailRequest));

            BigDecimal detailAmt = detailRequest.getQuantity().multiply(detailRequest.getUnitCost());
            BigDecimal detailAmtUsd = detailAmt.multiply(header.getExRateUsd());

            totalAmt = totalAmt.add(detailAmt);
            totalAmtUsd = totalAmtUsd.add(detailAmtUsd);

            if (StringUtils.equalsIgnoreCase(detailRequest.getBudgetType(), "Capex")) {
                capexUsd = capexUsd.add(detailAmtUsd);
            } else if (StringUtils.equalsIgnoreCase(detailRequest.getBudgetType(), "Opex")) {
                opexUsd = opexUsd.add(detailAmtUsd);
            }
        }

        Integer scale = getScale(header.getCurrency());
        header.setTotalAmt(totalAmt.setScale(scale, RoundingMode.HALF_UP));
        header.setTotalAmtUsd(totalAmtUsd.setScale(scale, RoundingMode.HALF_UP));
        header.setCapexUsd(capexUsd.setScale(scale, RoundingMode.HALF_UP));
        header.setOpexUsd(opexUsd.setScale(scale, RoundingMode.HALF_UP));

        //set default values
        if (header.getPoFlag() == null) {
            header.setPoFlag(0);
        }

        purchaseRequestMapper.createPurchaseRequestHeader(header);

        for (PCReqDetail detail : details) {
            detail.setReqId(header.getId());
            setGlCode(header, detail);
            purchaseRequestMapper.createPurchaseRequestDetail(detail);
        }

        purchaseRequestMapper.createPCActFlows(header.getId(), DEFAULT_USER);
        purchaseRequestMapper.createPCEventLogs(header.getId(), DEFAULT_USER);

        return header.getId();
    }

    public void createPoIfNeeded(InsightPurchaseRequestHeader header) {
        logger.info("check if need to create po");

        if (StringUtils.isBlank(header.getPoNum())
                && checkIfCostTypeRequirePOGenerateion(header.getCostType())) {
            poService.createPo(header.getId(), DEFAULT_USER);
            purchaseRequestMapper.updatePODateById(header.getId());
        }
    }

    private Integer getScale(String currency) {
        if (StringUtils.equalsAny(currency,"JPY", "KRW")) {
            return 0;
        }
        return 2;
    }

    private PCReqDetail convertToPCReqDetail(CreatePrDetailRequest request) {
        PCReqDetail detail = new PCReqDetail();
        BeanUtils.copyProperties(request, detail);

        if (StringUtils.isNotBlank(detail.getProductCode())) {
            //validate product code
            detail.setSrNum(detail.getProductCode());
        }

        return detail;
    }

    private PCReqHeader convertToPCReqHeader(CreatePrHeaderRequest headerRequest) {
        Date now = Calendar.getInstance().getTime();
        PCReqHeader header = new PCReqHeader();
        BeanUtils.copyProperties(headerRequest, header);
        header.setCreateUser(header.getCreateUser() != null ? header.getCreateUser() : DEFAULT_USER);
        header.setCreateDate(now);
        header.setLastUpdUser(header.getCreateUser() != null ? header.getCreateUser() : DEFAULT_USER);
        header.setLastUpdDate(now);
        header.setReqStatus("");
        header.setCurrentStep(5);
        header.setExRateUsd(headerRequest.getExrateUsd());

        EpicorLocation epicorLocation = locationMapper.getLocationByLocation(headerRequest.getShipToLoc());
        if (epicorLocation != null) {
            header.setShipToLocName(epicorLocation.getName());
            header.setShipToLocAdd1(epicorLocation.getAddr1());
            header.setShipToLocAdd2(epicorLocation.getAddr2());
            header.setShipToLocAdd3(epicorLocation.getAddr3());
            header.setShipToLocCity(epicorLocation.getCity());
            header.setShipToLocState(epicorLocation.getState());
            header.setShipToLocZip(epicorLocation.getZip());
        }

        InsightVendorInfo insightVendorInfo = purchaseRequestMapper.getVendorInfoByVendorCode(headerRequest.getVendorCode());
        if (insightVendorInfo != null) {
            header.setVendorName(insightVendorInfo.getName());
            header.setVendorType(insightVendorInfo.getType());
        }

        if (headerRequest.getExrateUsd() == null) {
            if (StringUtils.equalsIgnoreCase(headerRequest.getCurrency(), "USD")) {
                header.setExRateUsd(BigDecimal.ONE);
            } else {
                if (headerRequest.getBudgetId() != null) {
                    header.setExRateUsd(exRateMapper.getUsdExRateByBudgetId(headerRequest.getBudgetId(), headerRequest.getCurrency()));
                } else {
                    header.setExRateUsd(exRateMapper.getUsdExRate(headerRequest.getCurrency()));
                }
            }
        }
        return header;
    }

    public void setGlCode(PCReqHeader header, PCReqDetail detail) {
        if (StringUtils.isNotBlank(detail.getProductCode())) {
            ProductCodeGlCode productCodeGlCode = purchaseRequestMapper.getGlCodeByProductCode(detail.getProductCode());
            if (productCodeGlCode != null) {
                if (StringUtils.equalsIgnoreCase("Opex", detail.getBudgetType())) {
                    detail.setGlCode(productCodeGlCode.getOpexGLCode() + "-" + detail.getProductCode());
                    return;
                } else if (StringUtils.equalsIgnoreCase("Capex", detail.getBudgetType())) {
                    detail.setGlCode(productCodeGlCode.getCapexGLCode() + "-" + detail.getProductCode());
                    return;
                }
            }
            return;
        }

        if (StringUtils.isNotBlank(detail.getSrNum())) {
            String srNum = detail.getSrNum();
            if (StringUtils.startsWith(srNum, "SR")) {
                srNum = srNum.substring(2);
            }
            if (StringUtils.isNumeric(srNum)) {
                String glCode = purchaseRequestMapper.getGlCodeBySRNum(Integer.parseInt(srNum));
                if (StringUtils.isNotBlank(glCode)) {
                    detail.setGlCode("61101-" + glCode);
                    return;
                }
            }
        }

        List<String> glCodes = purchaseRequestMapper.getGlCodeByCostType(
                detail.getBudgetType(),
                header.getCostType(),
                detail.getCostCat(),
                detail.getCostSubcat(),
                header.getSignedCo() != null ? header.getSignedCo().toString() : null);

        if (!glCodes.isEmpty()) {
            detail.setGlCode(glCodes.get(0));
        }
    }

    private Boolean checkIfCostTypeRequirePOGenerateion(String costType) {
        return purchaseRequestMapper.getPOHandshakeConfigCount("%" + costType + "%") > 0;
    }

//    @Transactional
    public Integer postCreate(InsightPurchaseRequestHeader header) {
        createPoIfNeeded(header);
        purchaseRequestMapper.updatePrevCostItemOccupyFlag(header.getId());
        generateCostItem(header.getId());
        receiveCostItems(header.getId(), 60);
        return header.getId();
    }

    @Transactional
    public void postCreate(Integer prId, Boolean isInterCo) {
        InsightPurchaseRequestHeader header = purchaseRequestMapper.getHeader(prId);
        createPoIfNeeded(header);
        purchaseRequestMapper.updatePrevCostItemOccupyFlag(header.getId());
        generateCostItem(header.getId());
        receiveCostItems(header.getId(), null);
    }


    private void generateCostItem(Integer prId) {
        Integer generatedCostItemCnt = purchaseRequestMapper.getGeneratedCostItemCount(prId);
        if (generatedCostItemCnt == 0) {
            costItemMapper.createCostItemByPrId(prId);
            purchaseRequestMapper.updatePrevCostItemIdByPrId(prId);
            purchaseRequestMapper.updatePrevCostItemOccupyFlag(prId);

            updateCostItemPrevId(prId);
        }
    }

    @Transactional
    public void createPO(Integer prId) {
        InsightPurchaseRequestHeader header = purchaseRequestMapper.getHeader(prId);
        createPoIfNeeded(header);
    }
    @Transactional
    public void createCI(Integer prId) {
        generateCostItem(prId);
    }
    @Transactional
    public void autoReceiveCI(Integer prId, Integer maxLine) {
        receiveCostItems(prId, maxLine);
    }

    private void updateCostItemPrevId(Integer prId) {
        List<InsightPurchaseRequestDetail> details = purchaseRequestMapper.getDetails(prId);
        boolean isFirst = true;
        String firstOrderType = "";
        for (InsightPurchaseRequestDetail detail : details) {
            if (isFirst) {
                firstOrderType = detail.getOrderType();
            }

            if (StringUtils.equalsAny(firstOrderType, "NEW_SERVIC", "RENEW") && StringUtils.equals(detail.getOrderType(), "RENEW")) {
                costItemMapper.updateCostItemPrevId(detail.getPrevCostItemId(), detail.getId());
            }

            if (detail.getPrevCostItemId() != null) {
                InsightCostItem prevCostItem = costItemMapper.getCostItemById(detail.getPrevCostItemId());
                if (prevCostItem != null) {
                    costItemMapper.updateCostItemVendorAndServiceByDetailId(
                            detail.getId(),
                            prevCostItem.getVendorCircuitId(),
                            prevCostItem.getVendorDocNum(),
                            prevCostItem.getPccwgServiceId());
                }
            }
        }
    }

    private void receiveCostItems(Integer prId, Integer maxLine) {
        List<InsightReceiveDetail> details = purchaseRequestMapper.getPRReceiveDetails(prId);
        for (InsightReceiveDetail detail : details) {

            Integer existingRptCnt = costItemMapper.getReceiptLogCount(detail.getCiId());
            if (existingRptCnt > 0) {
                logger.info("there are receipt records for cost item [{}], skipping", detail.getCiId());
                continue;
            }

            if (detail.getReadyDate() == null) {
                detail.setReadyDate(detail.getStartDate());
            }
            detail.setReceiveDate(detail.getReadyDate());

            if (StringUtils.equals("MRC", detail.getItemCode())) {
                Calendar endDateCal = Calendar.getInstance();
                endDateCal.setTime(detail.getStartDate());
                endDateCal.add(Calendar.MONTH, detail.getReceiveQty().intValue());
                endDateCal.add(Calendar.DAY_OF_MONTH, -1);
                detail.setEndDate(endDateCal.getTime());
                detail.setReceiveQty(null);
            } else if (StringUtils.equals("NRC", detail.getItemCode())) {
                detail.setDateFrom(detail.getStartDate());
                detail.setDateTo(detail.getEndDate());
            }

            if (!StringUtils.equals("NRC", detail.getItemCode())) {
                detail.setPccwServiceId(costItemMapper.getPCCWGServiceIdByCostItemId(detail.getCiId()));
            } else {
                detail.setPccwServiceId("");
            }

            if (StringUtils.equals("NEW_GOODS", detail.getOrderType())) {
                detail.setMake("");
                detail.setModelNum("");
                detail.setPartNum("");
                detail.setSerialNum("");
            }
//            else {
//                detail.setEndDate(null);
//            }

            if (detail.getPrevId() != null && detail.getPrevId() > 0) {
                Calendar termDateCal = Calendar.getInstance();
                termDateCal.setTime(detail.getStartDate());
                termDateCal.add(Calendar.DAY_OF_MONTH, -1);

                detail.setTermDate(termDateCal.getTime());
            }

            if (StringUtils.equals("MRC", detail.getItemCode())) {
                receiveMRCCostItem(detail, null, maxLine);
            } else if (StringUtils.equals("NRC", detail.getItemCode())) {
                receiveNRCCostItem(detail);
            }
        }
    }

    public void receiveMRCCostItem(InsightReceiveDetail detail) {
    	receiveMRCCostItem(detail, null, null);
    }

    public void receiveMRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate) {
        receiveMRCCostItem(detail, ciLastPaidDate, null);
    }

    public void receiveMRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate, Integer maxLine) {
    	logger.info("=================== CIID: " + detail.getCiId() + ", startDate: " + detail.getStartDate() + ", endDate: " + detail.getEndDate() + ", receiveQty: " + detail.getReceiveQty() + ", ciLastPaidDate: " + ciLastPaidDate + ", maxLine: " + maxLine + " ===================");
        InsightCostItem costItem = costItemMapper.getCostItemById(detail.getCiId());

        costItemMapper.updateCostItemFirstReceiveInfo(
                detail.getCiId(),
                detail.getReadyDate(),
                detail.getStartDate(),
                detail.getEndDate(),
                BigDecimal.valueOf(1),
                detail.getReceiveDate(),
                detail.getMake(),
                detail.getPartNum(),
                detail.getModelNum(),
                detail.getSerialNum(),
                detail.getTermDate()
        );

		Calendar startDateCal = Calendar.getInstance();
		Date newReceiveStartDate = null;
        Date actualStartDate = detail.getStartDate();
		if (ciLastPaidDate == null)
			startDateCal.setTime(detail.getStartDate());
		else {
			Calendar cal = Calendar.getInstance();
			cal.setTime(ciLastPaidDate);
			cal.add(Calendar.DAY_OF_MONTH, 1);
			newReceiveStartDate = cal.getTime();
			startDateCal.setTime(newReceiveStartDate);
            actualStartDate = newReceiveStartDate;
		}
		BigDecimal remainingQty = costItem.getQuantity().setScale(4, RoundingMode.HALF_UP);
		Integer remainingBillingPeriod = costItem.getBillingPeriod();
		Integer startDayOfMonth = startDateCal.get(Calendar.DAY_OF_MONTH);
		Integer maxDayOfMonth = startDateCal.getActualMaximum(Calendar.DAY_OF_MONTH);
		BigDecimal firstRecvQty = new BigDecimal(maxDayOfMonth - startDayOfMonth + 1).divide(new BigDecimal(maxDayOfMonth), 4, RoundingMode.HALF_UP);
		Calendar sDate = Calendar.getInstance();
//		sDate.setTime(detail.getStartDate());
		sDate.setTime(startDateCal.getTime());
		Calendar eDate = Calendar.getInstance();
		eDate.setTime(detail.getEndDate());
		BigDecimal totalQuantityMonth = BigDecimal.ZERO;
        List<ReceiptLog> newReceiptLogs = new ArrayList<>();
        if (ciLastPaidDate != null) {
			boolean first = true;
    		Calendar tempStartDateCal = Calendar.getInstance();
			tempStartDateCal.setTime(detail.getStartDate());
    		Calendar tempEndDateCal = Calendar.getInstance();
    		tempEndDateCal.setTime(ciLastPaidDate);
        	while (tempStartDateCal.getTime().compareTo(ciLastPaidDate) <= 0) {
    			Date rDate = null;
    			Date fDate = null;
    			Date tDate = null;
    			fDate = tempStartDateCal.getTime();
				if (first) {
					rDate = detail.getReceiveDate();
					first = false;
				}
				else
					rDate = tempStartDateCal.getTime();
				if (tempStartDateCal.get(Calendar.YEAR) == tempEndDateCal.get(Calendar.YEAR) && tempStartDateCal.get(Calendar.MONTH) == tempEndDateCal.get(Calendar.MONTH)) {
					if (sDate.get(Calendar.YEAR) == tempEndDateCal.get(Calendar.YEAR) && sDate.get(Calendar.MONTH) == tempEndDateCal.get(Calendar.MONTH))
						break;
					tDate = ciLastPaidDate;
				}
				else {
					Calendar endDateCal = Calendar.getInstance();
					endDateCal.setTime(tempStartDateCal.getTime());
					endDateCal.set(Calendar.DAY_OF_MONTH, endDateCal.getActualMaximum(Calendar.DAY_OF_MONTH));
					tDate = endDateCal.getTime();
				}
                newReceiptLogs.add(new ReceiptLog(detail.getCiId(), rDate, new BigDecimal(0), fDate, tDate, 0));
                tempStartDateCal.add(Calendar.MONTH, 1);
                tempStartDateCal.set(Calendar.DAY_OF_MONTH, 1);
        	}
        }
		while (startDateCal.getTime().compareTo(detail.getEndDate()) <= 0) {
			Date rDate = null;
			Date fDate = null;
			Date tDate = null;
			BigDecimal qty = null;
			Integer cFlag = remainingBillingPeriod >= 0 ? 1: 0;
			fDate = startDateCal.getTime();
			if (startDateCal.get(Calendar.YEAR) == eDate.get(Calendar.YEAR) && startDateCal.get(Calendar.MONTH) == eDate.get(Calendar.MONTH)) {
				rDate = startDateCal.getTime();
				qty = costItem.getQuantity().subtract(totalQuantityMonth);
				tDate = detail.getEndDate();
			}
			else if (startDateCal.get(Calendar.YEAR) == sDate.get(Calendar.YEAR) && startDateCal.get(Calendar.MONTH) == sDate.get(Calendar.MONTH)) {
				if (ciLastPaidDate != null)
					rDate = startDateCal.getTime();
				else
					rDate = detail.getReceiveDate();
				Calendar endDateCal = Calendar.getInstance();
//				endDateCal.setTime(detail.getStartDate());
				endDateCal.setTime(startDateCal.getTime());
				endDateCal.set(Calendar.DAY_OF_MONTH, maxDayOfMonth);
				tDate = endDateCal.getTime();
				qty = firstRecvQty;
				cFlag = 1;
			}
			else {
				rDate = startDateCal.getTime();
				Calendar endDateCal = Calendar.getInstance();
				endDateCal.setTime(startDateCal.getTime());
				endDateCal.set(Calendar.DAY_OF_MONTH, endDateCal.getActualMaximum(Calendar.DAY_OF_MONTH));
				tDate = endDateCal.getTime();
				if (costItem.getQuantity().subtract(totalQuantityMonth).compareTo(BigDecimal.ONE) >= 0)
					qty = BigDecimal.ONE;
				else if (costItem.getQuantity().subtract(totalQuantityMonth).compareTo(BigDecimal.ZERO) >= 0 && costItem.getQuantity().subtract(totalQuantityMonth).compareTo(BigDecimal.ONE) < 0)
					qty = costItem.getQuantity().subtract(totalQuantityMonth);
				else
					qty = BigDecimal.ZERO;
			}
            newReceiptLogs.add(new ReceiptLog(detail.getCiId(), rDate, qty, fDate, tDate, cFlag));
			totalQuantityMonth = totalQuantityMonth.add(qty);
			remainingBillingPeriod -= cFlag;
			startDateCal.add(Calendar.MONTH, 1);
			startDateCal.set(Calendar.DAY_OF_MONTH, 1);

            if (maxLine != null && newReceiptLogs.size() >= maxLine) {
                break;
            }
		}
        costItemMapper.createReceiptLogs(newReceiptLogs);
        costItemMapper.updateCostItemTotalReceiveQty(detail.getCiId());
    }

    public void receiveNRCCostItem(InsightReceiveDetail detail) {
    	receiveNRCCostItem(detail, null);
    }

    public void receiveNRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate) {
        logger.info("******************* CIID: " + detail.getCiId() + ", startDate: " + detail.getStartDate() + ", endDate: " + detail.getEndDate() + ", receiveQty: " + detail.getReceiveQty() + ", ciLastPaidDate: " + ciLastPaidDate + " *******************");    	
        InsightCostItem costItem = costItemMapper.getCostItemById(detail.getCiId());

        if (costItem.getFirstReceiveQty() == null) {
            costItemMapper.updateCostItemFirstReceiveInfo(
                    detail.getCiId(),
                    detail.getReadyDate(),
                    detail.getStartDate(),
                    detail.getEndDate(),
                    detail.getReceiveQty(),
                    detail.getReceiveDate(),
                    detail.getMake(),
                    detail.getPartNum(),
                    detail.getModelNum(),
                    detail.getSerialNum(),
                    detail.getTermDate()
            );
        } else {
            BigDecimal totalReceiveQty = detail.getReceiveQty().add(costItem.getTotalReceiveQty());
            costItemMapper.updateCostItemReceiveInfo(
                    detail.getCiId(),
                    detail.getReadyDate(),
                    detail.getStartDate(),
                    detail.getEndDate(),
                    totalReceiveQty,
                    detail.getMake(),
                    detail.getPartNum(),
                    detail.getModelNum(),
                    detail.getSerialNum(),
                    detail.getTermDate()
            );
        }

        Calendar dateToCal = Calendar.getInstance();
        dateToCal.setTime(detail.getStartDate());
        if (costItem.getBillingPeriod() != null) {
            dateToCal.add(Calendar.MONTH, costItem.getBillingPeriod());
            dateToCal.set(Calendar.DAY_OF_MONTH, dateToCal.getActualMaximum(Calendar.DAY_OF_MONTH));
        }

		Calendar startDateCal = Calendar.getInstance();
		Date newReceiveStartDate = null;
		if (ciLastPaidDate == null)
			startDateCal.setTime(detail.getStartDate());
		else {
			Calendar cal = Calendar.getInstance();
			cal.setTime(ciLastPaidDate);
			cal.add(Calendar.DAY_OF_MONTH, 1);
			newReceiveStartDate = cal.getTime();
			startDateCal.setTime(newReceiveStartDate);
			if (StringUtils.equals("NEW_GOODS", detail.getOrderType())) {
				if (startDateCal.getTime().compareTo(dateToCal.getTime()) >= 0)
					startDateCal.setTime(dateToCal.getTime());
			}
			else {
				if (startDateCal.getTime().compareTo(detail.getEndDate()) >= 0)
					startDateCal.setTime(detail.getEndDate());
			}
		}
      if (StringUtils.equals("NEW_GOODS", detail.getOrderType())) {
        costItemMapper.createReceiptLog(
                detail.getCiId(),
                detail.getReceiveDate(),
                detail.getReceiveQty(),
                startDateCal.getTime(),
                dateToCal.getTime(),
                1
        );
      }
      else {
            costItemMapper.createReceiptLog(
                    detail.getCiId(),
                    detail.getReceiveDate(),
                    detail.getReceiveQty(),
                    startDateCal.getTime(),
                    detail.getEndDate(),
                    1
            );
      }
    }

    public void postCreatePr(Integer prId) {
        InsightPurchaseRequestHeader header = purchaseRequestMapper.getHeader(prId);
        postCreate(header);
    }

    private void validate(CreatePrHeaderRequest headerRequest) {
    }

    @Async
    public void postCreateAsync(Integer prId, Integer maxLine) {
        InsightPurchaseRequestHeader header = purchaseRequestMapper.getHeader(prId);
        createPoIfNeeded(header);
        purchaseRequestMapper.updatePrevCostItemOccupyFlag(header.getId());
        generateCostItem(header.getId());
        receiveCostItems(header.getId(), maxLine);
    }
}
