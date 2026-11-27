package com.pccwglobal.epicor.proxy.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.pccwglobal.epicor.proxy.jdbc.mapper.CostItemMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.PurchaseRequestMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.SupCntNovMapper;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcSupCntNov;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcSupCntNovParentChild;
import com.pccwglobal.epicor.proxy.vo.insight.InsightReceiveDetail;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqDetail;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqHeader;
import com.pccwglobal.epicor.proxy.vo.insight.ReqSeq;

@Service
public class SupCntNovServiceImpl implements SupCntNovService {

	private static final Logger logger = LoggerFactory.getLogger(SupCntNovServiceImpl.class);

	private static final String PROCESS_STATE_COPY_COST_ITEM = "COPY_COST_ITEM";
	private static final String PROCESS_STATE_CREATED_PR = "CREATED_PR";
	private static final String PROCESS_STATE_PO_NUM_UPDATED = "PO_NUM_UPDATED";
	private static final String PROCESS_STATE_COST_ITEM_GENERATED = "COST_ITEM_GENERATED";
	private static final String PROCESS_STATE_OLD_COST_ITEM_EDITED = "OLD_COST_ITEM_EDITED";
	private static final String PROCESS_STATE_PRORATA_OLD_RECEIPTS = "PRORATA_OLD_RECEIPTS";
	private static final String PROCESS_STATE_NOVATION_COMPLETE = "NOVATION_COMPLETE";
//	private static final String PROCESS_STATE_NOVATION_READY = "NOVATION_READY";
	private static final String PROCESS_STATE_VALIDATE_FAILURE = "VALIDATE_FAILURE";
	private static final String PROCESS_STATE_NOVATION_FAILURE = "NOVATION_FAILURE";
	private static final String ITEM_STATUS_ACTIVE = "Active";
	private static final String ITEM_STATUS_ORDERED = "Ordered";
	private static final String ITEM_STATUS_REASSIGNED = "Reassigned";
	private static final String ITEM_STATUS_VOID = "Void";
	private static final String ITEM_CODE_MRC = "MRC";
	private static final String ITEM_CODE_NRC = "NRC";
	private static final Integer PR_CURRENT_STEP_PROCESSED = 5;
	private static final String PR_LINE_ORDER_TYPE_ASSIGNMENT = "ASSIGNMENT";
	private static final String DEFAULT_USER = "api";

	final SupCntNovMapper scnMapper;
	final CostItemMapper ciMapper;
	final PurchaseRequestMapper prMapper;
	final PoService poService;
	final PrService prService;

	private Map<Integer, List<InsightPcSupCntNovParentChild>> parentChildMap = null;

	public SupCntNovServiceImpl(SupCntNovMapper scnMapper, CostItemMapper ciMapper, PurchaseRequestMapper prMapper, PoService poService, PrService prService) {
		this.scnMapper = scnMapper;
		this.ciMapper = ciMapper;
		this.prMapper = prMapper;
		this.poService = poService;
		this.prService = prService;
	}

	@Override
	public void novationReady() {
/*
		List<InsightPcSupCntNov> novationReadyList = scnMapper.getNovationReady();
		if (novationReadyList != null && novationReadyList.size() > 0) {
			for (InsightPcSupCntNov scn : novationReadyList) {
			  try {
				InsightCostItem ci = ciMapper.getCostItemById(scn.getCostItemId());
				boolean valid = true;
				if (ci == null) {
					valid = false;
					scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
					scn.setProcessRemark("When novating new cost item, old cost item does not exist");
				}
				else {
					scn.setCi(ci);
					if (!ITEM_STATUS_ACTIVE.equals(scn.getCi().getItemStatus())) {
						valid = false;
						scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
						scn.setProcessRemark("When novating new cost item, old cost item already not active");
					}
					else {
						BigDecimal matchedQty = ciMapper.getCostItemMatchedQty(scn.getCostItemId());
						if (matchedQty == null)
							matchedQty = new BigDecimal(0);
						scn.setMatchedQty(matchedQty);
						scn.setLastPaidDate(getCostItemLastPaidDate(scn.getCostItemId(), scn.getCi().getItemCode()));
						scn.setMissedQty(calculateMissedQty(scn.getEffectiveDate(), scn.getLastPaidDate(), scn.getCi()));
						scnMapper.updateTblPCSupCntNov(scn);
						Date startDate = scn.getEffectiveDate();
						if (scn.getCi().getStartDate().compareTo(scn.getEffectiveDate()) > 0)
							startDate = scn.getCi().getStartDate();
						ciMapper.updateCostItemQuantityStartDate(scn.getNewCostItemId(), scn.getCi().getQuantity().subtract(scn.getMatchedQty()).subtract(scn.getMissedQty()), startDate);
						scn.setNewCostItemQty(scn.getCi().getQuantity().subtract(scn.getMatchedQty()).subtract(scn.getMissedQty()));
						Calendar c = Calendar.getInstance();
						c.setTime(scn.getEffectiveDate());
						c.add(Calendar.DATE, -1);
						ciMapper.updateCostItemInfos(scn.getCostItemId(), ITEM_STATUS_REASSIGNED, (scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate())));
						scnMapper.unconfirmReceiptNotYetMatched(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
						scnMapper.proRataReceivingQty(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
						BigDecimal q = scnMapper.getRecevingQtyBeforeCurrentPeriod(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
						BigDecimal receivingQty = scn.getCi().getQuantity().subtract(q).subtract(scn.getNewCostItemQty());
						if (receivingQty.compareTo(new BigDecimal(0)) < 0)
							receivingQty = new BigDecimal(0);
						scnMapper.updateRemainingReceivingQty(receivingQty, scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
						ciMapper.updateCostItemStatus(scn.getNewCostItemId(), ITEM_STATUS_ACTIVE);
						List<InsightReceiveDetail> receiveDetails = prMapper.getPRReceiveDetails(scn.getNewReqId());
						if (receiveDetails != null) {
							for (InsightReceiveDetail detail : receiveDetails) {
								if (detail.getCiId().compareTo(scn.getNewCostItemId()) == 0) {
									if (detail.getReadyDate() == null)
										detail.setReceiveDate(detail.getStartDate());
									else
										detail.setReceiveDate(detail.getReadyDate());
									if (ITEM_CODE_MRC.equals(detail.getItemCode()))
										prService.receiveMRCCostItem(detail, scn.getLastPaidDate() == null ? scn.getLastPaidDate() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
									else if (ITEM_CODE_NRC.equals(detail.getItemCode()))
										prService.receiveNRCCostItem(detail, scn.getLastPaidDate() == null ? scn.getLastPaidDate() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
									scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_COMPLETE, "Novation complete", null, null, null, scn.getId());
									break;
								}
							}
						}
						Date prevIdTermDate = scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate());
						Calendar c2 = Calendar.getInstance();
						c2.setTime(prevIdTermDate);
						c2.add(Calendar.DATE, 1);
						if (c2.getTime().compareTo(scn.getCi().getEndDate()) > 0)
							c2.setTime(scn.getCi().getEndDate());
						ciMapper.updateCostItemInfos2(scn.getNewCostItemId(), scn.getCi().getReadyDate(), c2.getTime(), scn.getCi().getVendorDocNum(), scn.getCi().getVendorCircuitId(), scn.getCi().getPccwgServiceId(), scn.getCi().getSerialNum(), prevIdTermDate, c2.getTime());
						if (ITEM_CODE_NRC.equals(scn.getCi().getItemCode())) {
							List<InsightPcReceipts> overList = scnMapper.getOverMatchedReceipts(scn.getCostItemId());
							if (overList != null && overList.size() > 0) {
								BigDecimal overQty = new BigDecimal(0);
								for (InsightPcReceipts over : overList)
									overQty = overQty.add(over.getMatchedQty().subtract(over.getReceiveQty()));
								List<InsightPcReceipts> rList = scnMapper.getReceiptsWithMatchedQty(scn.getCostItemId());
								if (rList != null) {
									for (InsightPcReceipts r : rList) {
										if (r.getReceiveQty().compareTo(r.getMatchedQty()) > 0) {
											if (overQty.compareTo(r.getReceiveQty().subtract(r.getMatchedQty())) > 0) {
												scnMapper.updateReceiptQuantity(r.getId(), r.getMatchedQty());
												overQty = overQty.subtract(r.getReceiveQty().subtract(r.getMatchedQty()));
											}
											else {
												scnMapper.updateReceiptQuantity(r.getId(), r.getReceiveQty().subtract(overQty));
												break;
											}
										}
									}
								}
								if (overQty.compareTo(new BigDecimal(0)) == 0) {
									for (InsightPcReceipts over : overList)
										scnMapper.updateReceiptQuantity(over.getId(), over.getMatchedQty());
								}
								else {
									valid = false;
									scn.setProcessRemark("Old cost item has receipt(s) over matched record(s)");
								}
							}
						}
					}
				}
				if (!valid) {
					scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_FAILURE, "[Failed] " + scn.getProcessRemark(), null, null, null, scn.getId());
//					ciMapper.updateCostItemStatus(scn.getNewCostItemId(), ITEM_STATUS_VOID);
				}
			  }
			  catch (Exception e) {
				e.printStackTrace();
				scnMapper.logTblPCSupCntNov(PROCESS_STATE_VALIDATE_FAILURE, "[Failed] Unknown Exception.", null, null, null, scn.getId());
			  }
			}
		}
*/
	}

	@Override
	public void process(String identifier) {
		List<InsightPcSupCntNov> unprocessedlist = scnMapper.getUnprocessed(identifier);
		Date now = new Date();
		if (unprocessedlist != null && unprocessedlist.size() > 0) {
			List<InsightPcSupCntNovParentChild> parentChildList = scnMapper.getParentChild(identifier);
			if (parentChildList != null) {
				parentChildMap = new HashMap<Integer, List<InsightPcSupCntNovParentChild>>();
				for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
					List<InsightPcSupCntNovParentChild> pcList = parentChildMap.get(parentChild.getOriginalCostItemId());
					if (pcList == null)
						pcList = new ArrayList<InsightPcSupCntNovParentChild>();
					pcList.add(parentChild);
					parentChildMap.put(parentChild.getOriginalCostItemId(), pcList);
				}
			}
			Iterator<InsightPcSupCntNov> itr = unprocessedlist.iterator();
			Set<Integer> ciSet = new HashSet<Integer>();
			while (itr.hasNext()) {
				InsightPcSupCntNov scn = itr.next();
			  try {
				scn.setProcessDate(now);
				boolean valid = true;
				InsightCostItem ci = ciMapper.getCostItemById(scn.getCostItemId());
				if (ci == null) {
					valid = false;
					scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
					scn.setProcessRemark("Cost item does not exist");
				}
				else {
					scn.setCi(ci);
				  PCReqDetail d = scnMapper.getPCReqDetail(ci.getReqDetailId());
				  if (d == null) {
						valid = false;
						scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
						scn.setProcessRemark("Old Purchase Request record not found");
				  }
				  else {
					scn.setReqId(d.getReqId());
					scn.setDetail(d);
					BigDecimal matchedQty = ciMapper.getCostItemMatchedQty(scn.getCostItemId());
					if (matchedQty == null)
						matchedQty = new BigDecimal(0);
					scn.setMatchedQty(matchedQty);
					scn.setLastPaidDate(getCostItemLastPaidDate(scn.getCostItemId(), scn.getCi().getItemCode(), scn.getCi().getStartDate(), scn.getMatchedQty()));
//					scn.setLastPaidDate(getCostItemLastPaidDate(scn.getCostItemId(), scn.getCi().getItemCode()));
					if (scn.getCi().getEndDate() == null) {
						scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
						scn.setProcessRemark("End date is invalid");
						valid = false;
					}
					else {
						scn.setMissedQty(calculateMissedQty(scn.getEffectiveDate(), scn.getLastPaidDate(), scn.getCi()));
						valid = validateSupCntNov(scn);
					}
					if (valid) {
						if (ciSet.contains(scn.getCostItemId())) {
							valid = false;
							scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
							scn.setProcessRemark("Duplicate cost item found");
						}
						else {
//						  if (scn.getEffectiveDate().compareTo(now) > 0) {
//							valid = false;
//							scn.setProcessState("");
//							scn.setProcessRemark("Effective date not yet arrived. Novation will be automatically processed later");
//						  }
//						  else {
							ciSet.add(scn.getCostItemId());
							scn.setProcessState(PROCESS_STATE_COPY_COST_ITEM);
//						  }
						}
					}
					else
						scn.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
				  }
				}
//				logger.debug("reqId: [" + scn.getReqId() + "]");
				if (PROCESS_STATE_VALIDATE_FAILURE.equals(scn.getProcessState()))
					scn.setProcessRemark("[Failed] " + scn.getProcessRemark());
				scnMapper.updateTblPCSupCntNov(scn);
				scnMapper.updateTblPCSupCntNovAllParentChild(scn);
				if (!valid)
					itr.remove();
			  }
			  catch (Exception e) {
				e.printStackTrace();
				scnMapper.logTblPCSupCntNov(PROCESS_STATE_VALIDATE_FAILURE, "[Failed] Unknown Exception!", null, null, null, scn.getId());
				scnMapper.logTblPCSupCntNovParentChild(PROCESS_STATE_VALIDATE_FAILURE, "[Failed] Unknown Exception!", null, null, scn.getId());
				itr.remove();
			  }
			}
		}
		while (unprocessedlist != null && unprocessedlist.size() > 0) {
			logger.debug("size: " + unprocessedlist.size());
			unprocessedlist = preparePR(now, unprocessedlist);
		}
	}

	private Date getCostItemLastPaidDate(Integer costItemId, String itemCode, Date startDate, BigDecimal matchedQty) {
		if (ITEM_CODE_NRC.equals(itemCode))
//			return ciMapper.getNrcCostItemLastPaidDate(costItemId);
			return findLastPaidDate(startDate, matchedQty);
		else
			return ciMapper.getMrcCostItemLastPaidDate(costItemId);
	}

	private BigDecimal calculateMissedQty(Date effectiveDate, Date lastPaidDate, InsightCostItem ci) {
		if (ci.getStartDate().compareTo(effectiveDate) >= 0)
			return new BigDecimal (0);
		BigDecimal total = new BigDecimal(0);
		if (ci.getEndDate().compareTo(effectiveDate) >= 0) {
			Calendar c = Calendar.getInstance();
			c.setTime(effectiveDate);
			c.add(Calendar.DATE, -1);
			if (lastPaidDate == null) {
				if (ITEM_CODE_MRC.equals(ci.getItemCode()))
					return calculateQty(ci.getStartDate(), c.getTime()).setScale(4, RoundingMode.HALF_UP);
				else if (ITEM_CODE_NRC.equals(ci.getItemCode()))
					return ci.getQuantity().multiply(calculateQty(ci.getStartDate(), c.getTime())).divide(calculateQty(ci.getStartDate(), ci.getEndDate()), 4, RoundingMode.HALF_UP);
			}
			else if (lastPaidDate.compareTo(effectiveDate) < 0) {
				Calendar l = Calendar.getInstance();
				l.setTime(lastPaidDate);
				l.add(Calendar.DATE, 1);
				if (l.getTime().compareTo(effectiveDate) < 0) {
					if (ITEM_CODE_MRC.equals(ci.getItemCode()))
						return calculateQty(l.getTime(), c.getTime()).setScale(4, RoundingMode.HALF_UP);
					else if (ITEM_CODE_NRC.equals(ci.getItemCode()))
						return ci.getQuantity().multiply(calculateQty(l.getTime(), c.getTime())).divide(calculateQty(ci.getStartDate(), ci.getEndDate()), 4, RoundingMode.HALF_UP);
				}
			}
		}
		return total;
	}

	private Date findLastPaidDate(Date startDate, BigDecimal qty) {
		Calendar s = Calendar.getInstance();
		s.setTime(startDate);
		BigDecimal sfraction = new BigDecimal(0);
		if (s.get(Calendar.DAY_OF_MONTH) > 1)
			sfraction = new BigDecimal((double) (s.getActualMaximum(Calendar.DAY_OF_MONTH) - (s.get(Calendar.DAY_OF_MONTH) - 1)) / (double) s.getActualMaximum(Calendar.DAY_OF_MONTH));
		BigDecimal middle = qty.subtract(sfraction).setScale(0, RoundingMode.DOWN);
		BigDecimal efraction = qty.subtract(middle).subtract(sfraction);
		Date lastPaidDate = null;
		if (efraction.compareTo(new BigDecimal(0)) >= 0) {
			s.add(Calendar.DAY_OF_MONTH, -1);
			s.add(Calendar.MONTH, middle.intValue());
			s.set(Calendar.DAY_OF_MONTH, s.getActualMaximum(Calendar.DAY_OF_MONTH));
			BigDecimal day = efraction.multiply(new BigDecimal(s.getActualMaximum(Calendar.DAY_OF_MONTH)));
			day = day.setScale(0, RoundingMode.HALF_UP);
			s.add(Calendar.DAY_OF_MONTH, day.intValue());
			lastPaidDate = s.getTime();
		}
		else {
			BigDecimal day = qty.multiply(new BigDecimal(s.getActualMaximum(Calendar.DAY_OF_MONTH)));
			day = day.setScale(0, RoundingMode.HALF_UP);
			s.add(Calendar.DAY_OF_MONTH, day.intValue());
			lastPaidDate = s.getTime();
		}
		return lastPaidDate;
	}

	private BigDecimal calculateQty(Date startDate, Date endDate) {
		if (startDate == null)
			return new BigDecimal (0);
		if (endDate == null)
			return new BigDecimal (0);
		int qty = 0;
		Calendar s = Calendar.getInstance();
		s.setTime(startDate);
		Calendar e = Calendar.getInstance();
		e.setTime(endDate);
		if (s.get(Calendar.MONTH) > e.get(Calendar.MONTH))
			qty = 12 * (e.get(Calendar.YEAR) - 1 - s.get(Calendar.YEAR)) + (12 + e.get(Calendar.MONTH)) - s.get(Calendar.MONTH) - 1;
		else
			qty = 12 * (e.get(Calendar.YEAR) - s.get(Calendar.YEAR)) + e.get(Calendar.MONTH) - s.get(Calendar.MONTH) - 1;
		BigDecimal sfraction = new BigDecimal((double) (s.getActualMaximum(Calendar.DAY_OF_MONTH) - (s.get(Calendar.DAY_OF_MONTH) - 1)) / (double) s.getActualMaximum(Calendar.DAY_OF_MONTH));
		BigDecimal efraction = new BigDecimal((double) e.get(Calendar.DAY_OF_MONTH) / (double) e.getActualMaximum(Calendar.DAY_OF_MONTH));
		return new BigDecimal (qty).add (sfraction).add (efraction);
	}

	private Date findNewStartDate(InsightPcSupCntNovParentChild parentChild, Date effectiveDate) {
		Date newStartDate = effectiveDate;
		if (parentChild.getCi().getStartDate().compareTo(effectiveDate) > 0)
			newStartDate = parentChild.getCi().getStartDate();
		if (parentChild.getLastPaidDate() != null) {
			if (parentChild.getLastPaidDate().compareTo(effectiveDate) >= 0) {
				Calendar c = Calendar.getInstance();
				c.setTime(parentChild.getLastPaidDate());
				c.add(Calendar.DATE, 1);
				newStartDate = c.getTime();
			}
		}
		return newStartDate;
	}

	private Date findNewEndDate(InsightPcSupCntNovParentChild parentChild) {
		Date newEndDate = parentChild.getCi().getEndDate();
		if (parentChild.getCi().getTermDate() != null) {
			if (parentChild.getCi().getEndDate() == null)
				newEndDate = parentChild.getCi().getTermDate();
			else {
				if (parentChild.getCi().getTermDate().compareTo(parentChild.getCi().getEndDate()) < 0)
					newEndDate = parentChild.getCi().getTermDate();
			}
		}
		return newEndDate;
	}

	private BigDecimal calculateNewQty(String itemCode, Date startDate, Date endDate, Date effectiveDate, BigDecimal oldQty, Date oldStartDate) {
		if (startDate == null)
			return new BigDecimal (0);
		if (endDate == null)
			return new BigDecimal (0);
		if (effectiveDate == null)
			return new BigDecimal (0);
		if (oldStartDate == null)
			return new BigDecimal (0);
		if (endDate != null && endDate.compareTo(effectiveDate) < 0)
			return oldQty;
		if (ITEM_CODE_MRC.equals(itemCode)) {
			if (startDate != null && startDate.compareTo(effectiveDate) > 0)
				return calculateQty(startDate, endDate).setScale(4, RoundingMode.HALF_UP);
			return calculateQty(effectiveDate, endDate).setScale(4, RoundingMode.HALF_UP);
		}
		else if (ITEM_CODE_NRC.equals(itemCode)) {
			if (oldStartDate != null && oldStartDate.compareTo(effectiveDate) > 0)
				return oldQty;
			return oldQty.multiply(calculateQty(startDate, endDate)).divide(calculateQty(oldStartDate, endDate), 4, RoundingMode.HALF_UP);
		}
		return new BigDecimal(0);
	}

	private boolean validateSupCntNov(InsightPcSupCntNov scn) {
		if (scn.getVendorCode() == null || "".equals(scn.getVendorCode().trim())) {
			scn.setProcessRemark("Vendor code is not found");
			return false;
		}
		else if (!scn.getVendorCode().equals(scn.getCi().getVendorCode())) {
			scn.setProcessRemark("Vendor code invalid");
			return false;
		}
		if (scn.getNewSignedCo() == null) {
			scn.setProcessRemark("New company is not found");
			return false;
		}
		if (scn.getNewCcc() == null || "".equals(scn.getNewCcc().trim())) {
			scn.setProcessRemark("New company CCC is not found");
			return false;
		}
		if (scn.getEffectiveDate() == null) {
			scn.setProcessRemark("Effective date is not found");
			return false;
		}
		else {
			List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId()); 
			boolean needNovate = false;
			boolean allOccupied = true;
			if (parentChildList != null) {
				for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
					if (parentChild.needNovate(scn.getEffectiveDate())) {
						needNovate = true;
						InsightCostItem ci = ciMapper.getCostItemById(parentChild.getChildCostItemId());
						if (ci == null) {
							scn.setProcessRemark("CI" + parentChild.getChildCostItemId() + " does not exist");
							parentChild.setProcessRemark("[Failed] CI" + parentChild.getChildCostItemId() + " does not exist");
							parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
							scnMapper.updateTblPCSupCntNovParentChild(parentChild);
							return false;
						}
						else {
							parentChild.setCi(ci);
						  if (ci.getSignedCo() != null && ci.getSignedCo().intValue() != scn.getNewSignedCo().intValue()) {
							PCReqDetail d = scnMapper.getPCReqDetail(ci.getReqDetailId());
							if (d == null) {
								scn.setProcessRemark("Old Purchase Request of CI" + parentChild.getChildCostItemId() + " record not found");
								parentChild.setProcessRemark("[Failed] Old Purchase Request of CI" + parentChild.getChildCostItemId() + " record not found");
								parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
								scnMapper.updateTblPCSupCntNovParentChild(parentChild);
								return false;
							}
							else {
								parentChild.setDetail(d);
								BigDecimal matchedQty = ciMapper.getCostItemMatchedQty(parentChild.getChildCostItemId());
								if (matchedQty == null)
									matchedQty = new BigDecimal(0);
								parentChild.setMatchedQty(matchedQty);
								parentChild.setLastPaidDate(getCostItemLastPaidDate(parentChild.getChildCostItemId(), ci.getItemCode(), ci.getStartDate(), parentChild.getMatchedQty()));
//								parentChild.setLastPaidDate(getCostItemLastPaidDate(parentChild.getChildCostItemId(), ci.getItemCode()));
								if (ci.getEndDate() == null) {
									scn.setProcessRemark("End date of CI" + parentChild.getChildCostItemId() + " is invalid");
									parentChild.setProcessRemark("[Failed] End date of CI" + parentChild.getChildCostItemId() + " is invalid");
									parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
									scnMapper.updateTblPCSupCntNovParentChild(parentChild);
									return false;
								}
								else {
									parentChild.setMissedQty(calculateMissedQty(scn.getEffectiveDate(), parentChild.getLastPaidDate(), ci));
									if (ci.getQuantity().subtract(parentChild.getMatchedQty()).compareTo(new BigDecimal(0)) <= 0) {
										scn.setProcessRemark("CI" + parentChild.getChildCostItemId() + " remaining qty is not available");
										parentChild.setProcessRemark("[Failed] CI" + parentChild.getChildCostItemId() + " remaining qty is not available");
										parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
										scnMapper.updateTblPCSupCntNovParentChild(parentChild);
										return false;
									}
									if (ci.getQuantity().subtract(parentChild.getMatchedQty()).subtract(parentChild.getMissedQty()).compareTo(new BigDecimal(0)) <= 0) {
										scn.setProcessRemark("CI" + parentChild.getChildCostItemId() + " remaining qty is not  available");
										parentChild.setProcessRemark("[Failed] CI" + parentChild.getChildCostItemId() + " remaining qty is not  available");
										parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
										scnMapper.updateTblPCSupCntNovParentChild(parentChild);
										return false;
									}
									if (ci.getCostSubcat() != null && ci.getCostSubcat().startsWith("TAX")) {
										scn.setProcessRemark("Tax item of CI" + parentChild.getChildCostItemId() + " (" + ci.getCostSubcat() + ") is not allowed");
										parentChild.setProcessRemark("[Failed] Tax item of CI" + parentChild.getChildCostItemId() + " (" + ci.getCostSubcat() + ") is not allowed");
										parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
										scnMapper.updateTblPCSupCntNovParentChild(parentChild);
										return false;
									}
									if (ci.getOccupyFlag().compareTo(new Integer(0)) == 0)
										allOccupied = false;
								}
							}
						  }
						  else {
							scn.setProcessRemark("New company invalid");
							parentChild.setProcessRemark("[Failed] New company invalid");
							parentChild.setProcessState(PROCESS_STATE_VALIDATE_FAILURE);
							scnMapper.updateTblPCSupCntNovParentChild(parentChild);
							return false;
						  }
						}
					}
				}
			}
			if (!needNovate) {
				scn.setProcessRemark("Cost item is not need to novate");
				return false;
			}
			if (allOccupied) {
				scn.setProcessRemark("Cost item occupy flag occupied");
				return false;
			}
		}
		if (!ITEM_STATUS_ACTIVE.equals(scn.getCi().getItemStatus())) {
			boolean found = false;
			List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId()); 
			if (parentChildList != null) {
				for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
					if (ITEM_STATUS_ACTIVE.equals(parentChild.getItemStatus())) {
						found = true;
						break;
					}
				}
			}
			if (!found) {
				scn.setProcessRemark("Cost item is not Active");
				return false;
			}
		}
//		if (scn.getCi().getQuantity().subtract(scn.getMatchedQty()).compareTo(new BigDecimal(0)) <= 0) {
//			scn.setProcessRemark("Cost item remaining qty is not available");
//			return false;
//		}
//		if (scn.getCi().getQuantity().subtract(scn.getMatchedQty()).subtract(scn.getMissedQty()).compareTo(new BigDecimal(0)) <= 0) {
//			scn.setProcessRemark("Cost item remaining qty is not  available");
//			return false;
//		}
//		if (scn.getCi().getOccupyFlag().compareTo(new Integer(0)) != 0) {.compareTo(new Integer(0)) != 0
//			scn.setProcessRemark("Cost item occupy flag invalid");
//			return false;
//		}
//		if (scn.getCi().getCostSubcat() != null && scn.getCi().getCostSubcat().startsWith("TAX")) {
//			scn.setProcessRemark("Tax item (" + scn.getCi().getCostSubcat() + ") is not allowed");
//			return false;
//		}
		return true;
	}

	private List<InsightPcSupCntNov> preparePR(Date now, List<InsightPcSupCntNov> scnList) {
		List<InsightPcSupCntNov> list = new ArrayList<InsightPcSupCntNov>();
		String poNumNewSignedCo = "";
		Iterator<InsightPcSupCntNov> itr = scnList.iterator();
		while (itr.hasNext()) {
			InsightPcSupCntNov scn = itr.next();
			if ("".equals(poNumNewSignedCo)) {
				poNumNewSignedCo = (scn.getCi().getPoNum() == null ? "" : scn.getCi().getPoNum()) + "," + scn.getNewSignedCo();
				list.add(scn);
				itr.remove();
				if (scn.getCi().getPoNum() == null || "".equals(scn.getCi().getPoNum().trim()))
					break;
			}
			else {
				if (poNumNewSignedCo.equals((scn.getCi().getPoNum() == null ? "" : scn.getCi().getPoNum()) + "," + scn.getNewSignedCo())) {
					list.add(scn);
					itr.remove();
				}
			}
		}
		createPR(now, list);
		return scnList;
	}

	private void createPR(Date now, List<InsightPcSupCntNov> scnList) {
	  try {
		PCReqHeader header = null;
		List<PCReqDetail> details = new ArrayList<PCReqDetail>();
		List<Integer> ids = new ArrayList<Integer>();
		for (InsightPcSupCntNov scn : scnList) {
				logger.debug("SCN ID: [" + scn.getId() + "]");
		  List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId());
		  if (parentChildList != null) {
			for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
			  if (parentChild.needNovate(scn.getEffectiveDate())) {
//				InsightCostItem ci = ciMapper.getCostItemById(parentChild.getChildCostItemId());
//				parentChild.setCi(ci);
				PCReqDetail d = parentChild.getDetail();
//				parentChild.setDetail(d);
//				BigDecimal matchedQty = ciMapper.getCostItemMatchedQty(parentChild.getChildCostItemId());
//				if (matchedQty == null)
//					matchedQty = new BigDecimal(0);
//				parentChild.setMatchedQty(matchedQty);
//				parentChild.setLastPaidDate(getCostItemLastPaidDate(parentChild.getChildCostItemId(), ci.getItemCode()));
				d.setCcc(scn.getNewCcc());
//				if (parentChild.getCi().getStartDate().compareTo(scn.getEffectiveDate()) > 0)
//					d.setStartDate(parentChild.getCi().getStartDate());
//				else
//					d.setStartDate(scn.getEffectiveDate());
				d.setStartDate(findNewStartDate(parentChild, scn.getEffectiveDate()));
				logger.debug("startDate: [" + d.getStartDate() + "]");
//				d.setEndDate(parentChild.getCi().getEndDate());
				d.setEndDate(findNewEndDate(parentChild));
				logger.debug("endDate: [" + d.getEndDate() + "]");
//				if (parentChild.getCi().getEndDate() != null && parentChild.getCi().getEndDate().compareTo(scn.getEffectiveDate()) < 0)
//					d.setQuantity(parentChild.getCi().getQuantity());
//				else
//					d.setQuantity(parentChild.getCi().getQuantity().subtract(parentChild.getMatchedQty()).subtract(parentChild.getMissedQty()));
				d.setQuantity(calculateNewQty(parentChild.getCi().getItemCode(), d.getStartDate(), d.getEndDate(), scn.getEffectiveDate(), parentChild.getCi().getQuantity(), parentChild.getCi().getStartDate()));
				logger.debug("b4 - qty: [" + d.getQuantity() + "]");
				d.setQuantity(d.getQuantity().setScale(4, BigDecimal.ROUND_UP));
				logger.debug("after - qty: [" + d.getQuantity() + "]");
				d.setPrevCostItemId(parentChild.getChildCostItemId());
				d.setBudgetItemId(null);
				d.setSrNum(parentChild.getCi().getSrNum());
				d.setProjectNum(parentChild.getCi().getProjectNum());
				d.setCostCat(parentChild.getCi().getCostCat());
				d.setCostSubcat(parentChild.getCi().getCostSubcat());
				d.setReachCost(parentChild.getCi().getReachCost());
				d.setItemCode(parentChild.getCi().getItemCode());
				d.setDescription(parentChild.getCi().getDescription());
				d.setUom(parentChild.getCi().getUom());
				d.setUnitCost(parentChild.getCi().getUnitCost());
				d.setEvergreenFlag(parentChild.getCi().getEvergreenFlag());
				d.setBillingPeriod(parentChild.getCi().getBillingPeriod());
				d.setTermNoticeDay(parentChild.getCi().getTermNoticeDay());
				d.setPopId(parentChild.getCi().getPopID());
				d.setAendAddr(parentChild.getCi().getAendAddr());
				d.setBendAddr(parentChild.getCi().getBendAddr());
				d.setGlCode(parentChild.getCi().getGlCode());
				d.setWoNum(parentChild.getCi().getWoNum());
				d.setNomenclate(parentChild.getCi().getNomenclate());
				d.setMake(parentChild.getCi().getMake());
				d.setModelNum(parentChild.getCi().getModelNum());
				d.setPartNum(parentChild.getCi().getPartNum());
				d.setBudgetType(parentChild.getCi().getBudgetType());
				d.setPopIdBend(parentChild.getCi().getPopIDBend());
				d.setBandwidth(parentChild.getCi().getBandwidth());
				d.setBandwidthByMi(parentChild.getCi().getBandwidthByMI());
				d.setHalfCircuit(parentChild.getCi().getHalfCircuit());
				d.setIsProtected(parentChild.getCi().getProtect());
				d.setMiuPointUnit(parentChild.getCi().getMiuPointUnit());
				d.setMiuPointAmt(parentChild.getCi().getMiuPointAmt());
				d.setCostNature(parentChild.getCi().getCostNature());
				details.add(d);
				if (header == null) {
					header = scnMapper.getPCReqHeader(d.getReqId());
					header.setPoNum(null);
					header.setSignedCo(scn.getNewSignedCo());
					header.setVendorType(parentChild.getCi().getVendorType());
					header.setVendorCode(parentChild.getCi().getVendorCode());
					header.setCostType(parentChild.getCi().getCostType());
					header.setPoFlag(parentChild.getCi().getPoFlag());
					header.setLispoNum(parentChild.getCi().getLispoNum());
					header.setPoDate(parentChild.getCi().getPoDate());
					header.setCurrency(parentChild.getCi().getCurrency());
				}
			  }
			}
		  }
//				PCReqDetail d = scn.getDetail();
//				d.setCcc(scn.getNewCcc());
//				if (scn.getCi().getStartDate().compareTo(scn.getEffectiveDate()) > 0)
//					d.setStartDate(scn.getCi().getStartDate());
//				else
//					d.setStartDate(scn.getEffectiveDate());
//				logger.debug("startDate: [" + d.getStartDate() + "]");
//				d.setEndDate(scn.getCi().getEndDate());
//				logger.debug("endDate: [" + d.getEndDate() + "]");
//				if (scn.getCi().getEndDate() != null && scn.getCi().getEndDate().compareTo(scn.getEffectiveDate()) < 0)
//					d.setQuantity(scn.getCi().getQuantity());
//				else
//					d.setQuantity(scn.getCi().getQuantity().subtract(scn.getMatchedQty()).subtract(scn.getMissedQty()));
//				logger.debug("b4 - qty: [" + d.getQuantity() + "]");
//				d.setQuantity(d.getQuantity().setScale(4, BigDecimal.ROUND_UP));
//				logger.debug("after - qty: [" + d.getQuantity() + "]");
//				d.setPrevCostItemId(scn.getCostItemId());
//				d.setBudgetItemId(null);
//				d.setSrNum(scn.getCi().getSrNum());
//				d.setProjectNum(scn.getCi().getProjectNum());
//				d.setCostCat(scn.getCi().getCostCat());
//				d.setCostSubcat(scn.getCi().getCostSubcat());
//				d.setReachCost(scn.getCi().getReachCost());
//				d.setItemCode(scn.getCi().getItemCode());
//				d.setDescription(scn.getCi().getDescription());
//				d.setUom(scn.getCi().getUom());
//				d.setUnitCost(scn.getCi().getUnitCost());
//				d.setEvergreenFlag(scn.getCi().getEvergreenFlag());
//				d.setBillingPeriod(scn.getCi().getBillingPeriod());
//				d.setTermNoticeDay(scn.getCi().getTermNoticeDay());
//				d.setPopId(scn.getCi().getPopID());
//				d.setAendAddr(scn.getCi().getAendAddr());
//				d.setBendAddr(scn.getCi().getBendAddr());
//				d.setGlCode(scn.getCi().getGlCode());
//				d.setWoNum(scn.getCi().getWoNum());
//				d.setNomenclate(scn.getCi().getNomenclate());
//				d.setMake(scn.getCi().getMake());
//				d.setModelNum(scn.getCi().getModelNum());
//				d.setPartNum(scn.getCi().getPartNum());
//				d.setBudgetType(scn.getCi().getBudgetType());
//				d.setPopIdBend(scn.getCi().getPopIDBend());
//				d.setBandwidth(scn.getCi().getBandwidth());
//				d.setBandwidthByMi(scn.getCi().getBandwidthByMI());
//				d.setHalfCircuit(scn.getCi().getHalfCircuit());
//				d.setIsProtected(scn.getCi().getProtect());
//				d.setMiuPointUnit(scn.getCi().getMiuPointUnit());
//				d.setMiuPointAmt(scn.getCi().getMiuPointAmt());
//				d.setCostNature(scn.getCi().getCostNature());
//				details.add(d);
				ids.add(scn.getId());
//			if (header == null) {
//				header = scnMapper.getPCReqHeader(d.getReqId());
//				header.setPoNum(null);
//				header.setSignedCo(scn.getNewSignedCo());
//				header.setVendorType(scn.getCi().getVendorType());
//				header.setVendorCode(scn.getCi().getVendorCode());
//				header.setCostType(scn.getCi().getCostType());
//				header.setPoFlag(scn.getCi().getPoFlag());
//				header.setLispoNum(scn.getCi().getLispoNum());
//				header.setPoDate(scn.getCi().getPoDate());
//				header.setCurrency(scn.getCi().getCurrency());
//			}
		}
		if (header != null && details.size() > 0) {
			ReqSeq reqSeq = new ReqSeq();
			prMapper.getNextPRNormalID(reqSeq);
			header.setId(reqSeq.getId());
			header.setCurrentStep(PR_CURRENT_STEP_PROCESSED);
			header.setCreateDate(now);
			header.setCreateUser(DEFAULT_USER);
			header.setLastUpdDate(now);
			header.setLastUpdUser(DEFAULT_USER);
			header.setRequestDate(now);
			header.setBudgetId(null);
			header.setPoDate(now);
			prMapper.createPurchaseRequestHeader(header);
			int lineNum = 0;
			for (PCReqDetail detail : details) {
				lineNum ++;
				detail.setId(null);
				detail.setLineNum(lineNum);
				detail.setOrderType(PR_LINE_ORDER_TYPE_ASSIGNMENT);
				detail.setReqId(header.getId());
				detail.setPrevPrLineId(new Integer(0));
//				logger.debug("quantity: [" + detail.getQuantity() + "]");
				prMapper.createPurchaseRequestDetail(detail);
			}
			for (Integer id : ids)
				scnMapper.logTblPCSupCntNov(PROCESS_STATE_CREATED_PR, "Purchase Request created (ID: " + header.getId() + ")", header.getId(), null, null, id);
			poService.createPo(header.getId(), DEFAULT_USER);
			for (Integer id : ids)
				scnMapper.logTblPCSupCntNov(PROCESS_STATE_PO_NUM_UPDATED, "PO number updated", null, null, null, id);
			prMapper.createPCActFlows(header.getId(), DEFAULT_USER);
			prMapper.createPCEventLogs(header.getId(), DEFAULT_USER);
			Integer generatedCostItemCnt = prMapper.getGeneratedCostItemCount(header.getId());
			if (generatedCostItemCnt == 0) {
				ciMapper.createCostItemByPrId(header.getId());
//				prMapper.updatePrevCostItemOccupyFlag(header.getId());
				List<Integer> prevCiList = scnMapper.getPrevCostItemIds(header.getId());
				if (prevCiList != null) {
					for (Integer ciid : prevCiList)
						scnMapper.updateCostItemOccupyFlag(ciid);
				}
			}
			for (Integer id : ids)
				scnMapper.logTblPCSupCntNov(PROCESS_STATE_COST_ITEM_GENERATED, "Cost item generated", null, null, null, id);
			List<InsightReceiveDetail> receiveDetails = prMapper.getPRReceiveDetails(header.getId());
			for (Integer id : ids) {
				for (InsightPcSupCntNov scn : scnList) {
					if (id.compareTo(scn.getId()) == 0) {
						Integer newCostItemId = null;
						String newPoNum = null;
						List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId());
						if (parentChildList != null) {
							for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
								if (parentChild.needNovate(scn.getEffectiveDate())) {
									Calendar c = Calendar.getInstance();
									c.setTime(scn.getEffectiveDate());
									c.add(Calendar.DATE, -1);
//									if (scn.getEffectiveDate().compareTo(now) <= 0)
										ciMapper.updateCostItemInfos(parentChild.getChildCostItemId(), ITEM_STATUS_REASSIGNED, (parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate())));
//									Integer newReqDetailId = null;
									if (receiveDetails != null) {
										for (InsightReceiveDetail detail : receiveDetails) {
											if (detail.getPrevId().compareTo(parentChild.getChildCostItemId()) == 0) {
												detail.setReadyDate(scn.getEffectiveDate());
//												newReqDetailId = detail.getReqDetailId();
//												if (scn.getCostItemId().intValue() == parentChild.getChildCostItemId().intValue()) {
													newCostItemId = detail.getCiId();
													newPoNum = detail.getPoNum();
													parentChild.setNewCostItemId(newCostItemId);
													parentChild.setNewCostItemQty(detail.getReceiveQty());
//												}
											}
										}
									}
//									if (scn.getEffectiveDate().compareTo(now) <= 0) {
//										scnMapper.unconfirmReceiptNotYetMatched(parentChild.getChildCostItemId(), parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate()));
										scnMapper.unconfirmReceiptNotYetMatched(parentChild.getChildCostItemId(), c.getTime());
									  if (ITEM_CODE_NRC.equals(parentChild.getCi().getItemCode())) {
//										scnMapper.proRataReceivingQty(parentChild.getChildCostItemId(), parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate()));
/*
										BigDecimal q = scnMapper.getRecevingQtyBeforeCurrentPeriod(parentChild.getChildCostItemId(), parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate()));
										BigDecimal receivingQty = parentChild.getCi().getQuantity().subtract(q).subtract(parentChild.getNewCostItemQty());
										if (receivingQty.compareTo(new BigDecimal(0)) < 0)
											receivingQty = new BigDecimal(0);
										scnMapper.updateRemainingReceivingQty(receivingQty, parentChild.getChildCostItemId(), parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate()));
*/
										BigDecimal receivingQty = parentChild.getCi().getQuantity().subtract(parentChild.getNewCostItemQty());
										scnMapper.updateRemainingReceivingQty(receivingQty, parentChild.getChildCostItemId(), parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate()));
									  }
										scnMapper.logTblPCSupCntNov(PROCESS_STATE_PRORATA_OLD_RECEIPTS, "Pro-rata old receiving quantity", null, null, null, id);
										scnMapper.logTblPCSupCntNovParentChild(PROCESS_STATE_PRORATA_OLD_RECEIPTS, "Pro-rata old receiving quantity", null, parentChild.getId(), id);
//									}
								}
							}
						}
//						Calendar c = Calendar.getInstance();
//						c.setTime(scn.getEffectiveDate());
//						c.add(Calendar.DATE, -1);
//						if (scn.getEffectiveDate().compareTo(now) <= 0)
//							ciMapper.updateCostItemInfos(scn.getCostItemId(), ITEM_STATUS_REASSIGNED, (scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate())));
//						Integer newReqDetailId = null;
//						Integer newCostItemId = null;
//						String newPoNum = null;
//						if (receiveDetails != null) {
//							for (InsightReceiveDetail detail : receiveDetails) {
//								if (detail.getPrevId().compareTo(scn.getCostItemId()) == 0) {
//									detail.setReadyDate(scn.getEffectiveDate());
//									newReqDetailId = detail.getReqDetailId();
//									newCostItemId = detail.getCiId();
//									newPoNum = detail.getPoNum();
//									scn.setNewCostItemId(newCostItemId);
//									scn.setNewCostItemQty(detail.getReceiveQty());
//								}
//							}
//						}
//						logger.debug("newCostItemId: [" + newCostItemId + "], EffectiveDate: [" + scn.getEffectiveDate() + "], VendorDocNum: [" + scn.getCi().getVendorDocNum() + "], VendorCircuitId: [" + scn.getCi().getVendorCircuitId() + "], PccwgServiceId: [" + scn.getCi().getPccwgServiceId() + "], SerialNum: [" + scn.getCi().getSerialNum() + "], prevIDTermDate: [" + c.getTime() + "]");
//						ciMapper.updateCostItemInfos2(newCostItemId, scn.getEffectiveDate(), scn.getCi().getVendorDocNum(), scn.getCi().getVendorCircuitId(), scn.getCi().getPccwgServiceId(), scn.getCi().getSerialNum(), c.getTime());
						scnMapper.logTblPCSupCntNov(PROCESS_STATE_OLD_COST_ITEM_EDITED, "Old cost item edited", null, newCostItemId, newPoNum, id);
//						if (scn.getEffectiveDate().compareTo(now) <= 0) {
//							scnMapper.unconfirmReceiptNotYetMatched(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
//							scnMapper.proRataReceivingQty(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
//							BigDecimal q = scnMapper.getRecevingQtyBeforeCurrentPeriod(scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
//							BigDecimal receivingQty = scn.getCi().getQuantity().subtract(q).subtract(scn.getNewCostItemQty());
//							if (receivingQty.compareTo(new BigDecimal(0)) < 0)
//								receivingQty = new BigDecimal(0);
//							scnMapper.updateRemainingReceivingQty(receivingQty, scn.getCostItemId(), scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate()));
//							scnMapper.logTblPCSupCntNov(PROCESS_STATE_PRORATA_OLD_RECEIPTS, "Pro-rata old receiving quantity", null, null, null, id);
//						}
						break;
					}
				}
			}
			if (receiveDetails != null) {
				for (InsightReceiveDetail detail : receiveDetails) {
					for (InsightPcSupCntNov scn : scnList) {
						List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId());
						if (parentChildList != null) {
							for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
								if (parentChild.needNovate(scn.getEffectiveDate())) {
									if (parentChild.getNewCostItemId() != null && detail.getCiId().compareTo(parentChild.getNewCostItemId()) == 0) {
										Calendar c = Calendar.getInstance();
										c.setTime(scn.getEffectiveDate());
										c.add(Calendar.DATE, -1);
//										if (scn.getEffectiveDate().compareTo(now) <= 0) {
											if (detail.getReadyDate() == null)
												detail.setReceiveDate(detail.getStartDate());
											else
												detail.setReceiveDate(detail.getReadyDate());
											if (!ITEM_STATUS_ORDERED.equals(parentChild.getCi().getItemStatus())) {
												if (ITEM_CODE_MRC.equals(detail.getItemCode()))
													prService.receiveMRCCostItem(detail, (parentChild.getLastPaidDate() == null ? parentChild.getLastPaidDate() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate())));
												else if (ITEM_CODE_NRC.equals(detail.getItemCode()))
													prService.receiveNRCCostItem(detail, (parentChild.getLastPaidDate() == null ? parentChild.getLastPaidDate() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate())));
											}
//										}
										break;
									}
								}
							}
						}
//						if (detail.getCiId().compareTo(scn.getNewCostItemId()) == 0) {
//							Calendar c = Calendar.getInstance();
//							c.setTime(scn.getEffectiveDate());
//							c.add(Calendar.DATE, -1);
//							if (scn.getEffectiveDate().compareTo(now) <= 0) {
//								if (detail.getReadyDate() == null)
//									detail.setReceiveDate(detail.getStartDate());
//								else
//									detail.setReceiveDate(detail.getReadyDate());
//								if (ITEM_CODE_MRC.equals(detail.getItemCode()))
//									prService.receiveMRCCostItem(detail, (scn.getLastPaidDate() == null ? scn.getLastPaidDate() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate())));
//								else if (ITEM_CODE_NRC.equals(detail.getItemCode()))
//									prService.receiveNRCCostItem(detail, (scn.getLastPaidDate() == null ? scn.getLastPaidDate() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate())));
//							}
//							break;
//						}
					}
				}
			}
			for (Integer id : ids) {
				boolean valid = true;
//				boolean novatReady = false;
				for (InsightPcSupCntNov scn : scnList) {
					if (id.compareTo(scn.getId()) == 0) {
						List<InsightPcSupCntNovParentChild> parentChildList = parentChildMap.get(scn.getCostItemId());
						if (parentChildList != null) {
							for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
								if (parentChild.needNovate(scn.getEffectiveDate())) {
									Calendar c = Calendar.getInstance();
									c.setTime(scn.getEffectiveDate());
									c.add(Calendar.DATE, -1);
									Integer newCostItemId = parentChild.getNewCostItemId();
									Date prevIdTermDate = parentChild.getLastPaidDate() == null ? c.getTime() : (parentChild.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : parentChild.getLastPaidDate());
									logger.debug("prevIdTermDate: [" + prevIdTermDate + "]");
									Calendar c2 = Calendar.getInstance();
									c2.setTime(prevIdTermDate);
									c2.add(Calendar.DATE, 1);
									if (c2.getTime().compareTo(parentChild.getCi().getEndDate()) > 0)
										c2.setTime(parentChild.getCi().getEndDate());
									logger.debug("4. newCostItemId: [" + newCostItemId + "], ReadyDate: [" + parentChild.getCi().getReadyDate() + "], RecvStartDate: [" + c2.getTime() + "], VendorDocNum: [" + parentChild.getCi().getVendorDocNum() + "], VendorCircuitId: [" + parentChild.getCi().getVendorCircuitId() + "], PccwgServiceId: [" + parentChild.getCi().getPccwgServiceId() + "], SerialNum: [" + parentChild.getCi().getSerialNum() + "], prevIDTermDate: [" + prevIdTermDate + "], startDate: [" + parentChild.getCi().getStartDate() + "], effectiveDate: [" + scn.getEffectiveDate() + "]");
									ciMapper.updateCostItemInfos2(newCostItemId, parentChild.getCi().getReadyDate(), c2.getTime(), parentChild.getCi().getVendorDocNum(), parentChild.getCi().getVendorCircuitId(), parentChild.getCi().getPccwgServiceId(), parentChild.getCi().getSerialNum(), prevIdTermDate, (parentChild.getCi().getStartDate().compareTo(scn.getEffectiveDate()) >= 0 ? parentChild.getCi().getStartDate() : c2.getTime()));
//									if (scn.getEffectiveDate().compareTo(now) > 0) {
//										ciMapper.updateCostItemStatus(newCostItemId, ITEM_STATUS_ORDERED);
										ciMapper.updateCostItemStatus(newCostItemId, parentChild.getCi().getItemStatus());
//										novatReady = true;
//									}
									if (ITEM_CODE_NRC.equals(parentChild.getCi().getItemCode())) {
										List<InsightPcReceipts> overList = scnMapper.getOverMatchedReceipts(parentChild.getChildCostItemId());
										if (overList != null && overList.size() > 0) {
											BigDecimal overQty = new BigDecimal(0);
											for (InsightPcReceipts over : overList)
												overQty = overQty.add(over.getMatchedQty().subtract(over.getReceiveQty()));
											List<InsightPcReceipts> rList = scnMapper.getReceiptsWithMatchedQty(parentChild.getChildCostItemId());
											if (rList != null) {
												for (InsightPcReceipts r : rList) {
													if (r.getReceiveQty().compareTo(r.getMatchedQty()) > 0) {
														if (overQty.compareTo(r.getReceiveQty().subtract(r.getMatchedQty())) > 0) {
															scnMapper.updateReceiptQuantity(r.getId(), r.getMatchedQty());
															overQty = overQty.subtract(r.getReceiveQty().subtract(r.getMatchedQty()));
														}
														else {
															scnMapper.updateReceiptQuantity(r.getId(), r.getReceiveQty().subtract(overQty));
															overQty = new BigDecimal(0);
															break;
														}
													}
												}
											}
											if (overQty.compareTo(new BigDecimal(0)) == 0) {
												for (InsightPcReceipts over : overList)
													scnMapper.updateReceiptQuantity(over.getId(), over.getMatchedQty());
											}
											else {
												valid = false;
												scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_FAILURE, "[Failed]Old cost item has receipt(s) over matched record(s)", null, null, null, id);
												scnMapper.logTblPCSupCntNovParentChild(PROCESS_STATE_NOVATION_FAILURE, "[Failed]Old cost item has receipt(s) over matched record(s)", null, parentChild.getId(), id);
											}
										}
									}
								}
							}
							if (valid) {
								for (InsightPcSupCntNovParentChild parentChild : parentChildList) {
									if (parentChild.needNovate(scn.getEffectiveDate()))
										scnMapper.logTblPCSupCntNovParentChild(PROCESS_STATE_NOVATION_COMPLETE, "Novation complete", parentChild.getNewCostItemId(), parentChild.getId(), id);
								}
							}
						}
//						Calendar c = Calendar.getInstance();
//						c.setTime(scn.getEffectiveDate());
//						c.add(Calendar.DATE, -1);
//						Integer newCostItemId = scn.getNewCostItemId();
//						Date prevIdTermDate = scn.getLastPaidDate() == null ? c.getTime() : (scn.getLastPaidDate().compareTo(c.getTime()) < 0 ? c.getTime() : scn.getLastPaidDate());
//						logger.debug("prevIdTermDate: [" + prevIdTermDate + "]");
//						Calendar c2 = Calendar.getInstance();
//						c2.setTime(prevIdTermDate);
//						c2.add(Calendar.DATE, 1);
//						if (c2.getTime().compareTo(scn.getCi().getEndDate()) > 0)
//							c2.setTime(scn.getCi().getEndDate());
//						logger.debug("4. newCostItemId: [" + newCostItemId + "], ReadyDate: [" + scn.getCi().getReadyDate() + "], RecvStartDate: [" + c2.getTime() + "], VendorDocNum: [" + scn.getCi().getVendorDocNum() + "], VendorCircuitId: [" + scn.getCi().getVendorCircuitId() + "], PccwgServiceId: [" + scn.getCi().getPccwgServiceId() + "], SerialNum: [" + scn.getCi().getSerialNum() + "], prevIDTermDate: [" + prevIdTermDate + "], startDate: [" + c2.getTime() + "]");
//						ciMapper.updateCostItemInfos2(newCostItemId, scn.getCi().getReadyDate(), c2.getTime(), scn.getCi().getVendorDocNum(), scn.getCi().getVendorCircuitId(), scn.getCi().getPccwgServiceId(), scn.getCi().getSerialNum(), prevIdTermDate, (scn.getCi().getStartDate().compareTo(scn.getEffectiveDate()) > 0 ? scn.getCi().getStartDate() : c2.getTime()));
//						if (scn.getEffectiveDate().compareTo(now) > 0) {
//							ciMapper.updateCostItemStatus(newCostItemId, ITEM_STATUS_ORDERED);
//							novatReady = true;
//						}
//						if (ITEM_CODE_NRC.equals(scn.getCi().getItemCode())) {
//							List<InsightPcReceipts> overList = scnMapper.getOverMatchedReceipts(scn.getCostItemId());
//							if (overList != null && overList.size() > 0) {
//								BigDecimal overQty = new BigDecimal(0);
//								for (InsightPcReceipts over : overList)
//									overQty = overQty.add(over.getMatchedQty().subtract(over.getReceiveQty()));
//								List<InsightPcReceipts> rList = scnMapper.getReceiptsWithMatchedQty(scn.getCostItemId());
//								if (rList != null) {
//									for (InsightPcReceipts r : rList) {
//										if (r.getReceiveQty().compareTo(r.getMatchedQty()) > 0) {
//											if (overQty.compareTo(r.getReceiveQty().subtract(r.getMatchedQty())) > 0) {
//												scnMapper.updateReceiptQuantity(r.getId(), r.getMatchedQty());
//												overQty = overQty.subtract(r.getReceiveQty().subtract(r.getMatchedQty()));
//											}
//											else {
//												scnMapper.updateReceiptQuantity(r.getId(), r.getReceiveQty().subtract(overQty));
//												overQty = new BigDecimal(0);
//												break;
//											}
//										}
//									}
//								}
//								if (overQty.compareTo(new BigDecimal(0)) == 0) {
//									for (InsightPcReceipts over : overList)
//										scnMapper.updateReceiptQuantity(over.getId(), over.getMatchedQty());
//								}
//								else {
//									valid = false;
//									scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_FAILURE, "[Failed]Old cost item has receipt(s) over matched record(s)", null, null, null, id);
//								}
//							}
//						}
					}
				}
			  if (valid) {
//				if (novatReady)
//					scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_READY, "Novation ready", null, null, null, id);
//				else
					scnMapper.logTblPCSupCntNov(PROCESS_STATE_NOVATION_COMPLETE, "Novation complete", null, null, null, id);
			  }
			}
		}
	  }
	  catch (Exception e) {
		logger.error("Ops!", e);
		for (InsightPcSupCntNov scn : scnList)
			scnMapper.logTblPCSupCntNov(PROCESS_STATE_VALIDATE_FAILURE, "[Failed] Unknown Exception", null, null, null, scn.getId());
	  }
	}

}
