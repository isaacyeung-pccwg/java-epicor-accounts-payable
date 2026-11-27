package com.pccwglobal.epicor.proxy.jdbc.mapper;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcSupCntNov;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcSupCntNovParentChild;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqDetail;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqHeader;

@Mapper
public interface SupCntNovMapper {

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "identifier", column = "Identifier"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "matchedQty", column = "MatchedQty"),
			@Result(property = "newSignedCo", column = "NewSignedCo"),
			@Result(property = "newCcc", column = "NewCcc"),
			@Result(property = "effectiveDate", column = "EffectiveDate"),
			@Result(property = "newCostItemId", column = "NewCostItemID"),
			@Result(property = "newReqId", column = "NewReqID"),
			@Result(property = "newPoNum", column = "NewPONum"),
	})
	@Select("SELECT * FROM tblPCSupCntNov WHERE EffectiveDate < NOW() AND ProcessState = 'NOVATION_READY' ORDER BY ID")
	List<InsightPcSupCntNov> getNovationReady();

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "identifier", column = "Identifier"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "costItemId", column = "CostItemId"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "newSignedCo", column = "NewSignedCo"),
			@Result(property = "newCcc", column = "NewCcc"),
			@Result(property = "effectiveDate", column = "EffectiveDate"),
	})
	@Select("<script>SELECT * FROM tblPCSupCntNov WHERE<if test='identifier == null'> EffectiveDate &lt; NOW() AND</if> ProcessState IS NULL<if test='identifier != null'> AND Identifier = #{identifier}</if> ORDER BY ID</script>")
	List<InsightPcSupCntNov> getUnprocessed(String identifier);

	@Update("UPDATE tblPCSupCntNov SET Identifier = #{scn.identifier}"
			+ ", RecordDate = #{scn.recordDate}"
			+ ", ProcessDate = #{scn.processDate}"
			+ ", ProcessState = #{scn.processState}"
			+ ", ProcessRemark = #{scn.processRemark}"
			+ ", CostItemID = #{scn.costItemId}"
			+ ", ReqID = #{scn.reqId}"
			+ ", SignedCo = #{scn.ci.signedCo}"
			+ ", PrevID = #{scn.ci.prevId}"
			+ ", VendorCode = #{scn.vendorCode}"
			+ ", PONum = #{scn.ci.poNum}"
			+ ", StartDate = #{scn.ci.startDate}"
			+ ", EndDate = #{scn.ci.endDate}"
			+ ", CCC = #{scn.ci.ccc}"
			+ ", MatchedQty = #{scn.matchedQty}"
			+ ", NewSignedCo = #{scn.newSignedCo}"
			+ ", NewCcc = #{scn.newCcc}"
			+ ", EffectiveDate = #{scn.effectiveDate}"
			+ " WHERE ID = #{scn.id}"
			)
	void updateTblPCSupCntNov(@Param("scn") InsightPcSupCntNov supCntNov);

	@Update("<script>UPDATE tblPCSupCntNov SET ProcessState = #{state}, ProcessRemark = #{remark}, ProcessDate = NOW()<if test='newReqId != null'>, NewReqID = #{newReqId}</if><if test='newCostItemId != null'>, NewCostItemID = #{newCostItemId}</if><if test='newPoNum != null'>, NewPONum = #{newPoNum}</if> WHERE ID = #{id}</script>")
	void logTblPCSupCntNov(String state, String remark, Integer newReqId, Integer newCostItemId, String newPoNum, Integer id);

	@Update("UPDATE tblPCSupCntNovParentChild SET ProcessDate = NOW()"
			+ ", ProcessState = #{scn.processState}"
			+ ", ProcessRemark = #{scn.processRemark}"
			+ " WHERE SupCntNovID = #{scn.id} AND (ProcessState IS NULL OR ProcessState != 'VALIDATE_FAILURE')"
			)
	void updateTblPCSupCntNovAllParentChild(@Param("scn") InsightPcSupCntNov supCntNov);

	@Update("UPDATE tblPCSupCntNovParentChild SET ProcessDate = NOW()"
			+ ", ProcessState = #{pc.processState}"
			+ ", ProcessRemark = #{pc.processRemark}"
			+ " WHERE ID = #{pc.id}"
			)
	void updateTblPCSupCntNovParentChild(@Param("pc") InsightPcSupCntNovParentChild parentChild);

	@Update("<script>UPDATE tblPCSupCntNovParentChild SET ProcessState = #{state}, ProcessRemark = #{remark}, ProcessDate = NOW()<if test='newCostItemId != null'>, NewCostItemID = #{newCostItemId}</if> WHERE<if test='id != null'> ID = #{id} AND</if> SupCntNovID = #{scnId} AND (ProcessState IS NULL OR ProcessState != 'VALIDATE_FAILURE')</script>")
	void logTblPCSupCntNovParentChild(String state, String remark, Integer newCostItemId, Integer id, Integer scnId);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "projectId", column = "ProjectID"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "costType", column = "CostType"),
		@Result(property = "vendorType", column = "VendorType"),
		@Result(property = "vendorCode", column = "VendorCode"),
		@Result(property = "description", column = "Description"),
		@Result(property = "poFlag", column = "POFlag"),
		@Result(property = "currency", column = "Currency"),
		@Result(property = "exRateUsd", column = "ExRate_USD"),
		@Result(property = "poNum", column = "PONum"),
		@Result(property = "poLineNum", column = "POLineNum"),
		@Result(property = "lispoNum", column = "LISPONum"),
		@Result(property = "poDate", column = "PODate"),
		@Result(property = "vendorName", column = "VendorName"),
		@Result(property = "reqStatus", column = "ReqStatus"),
		@Result(property = "currentStep", column = "CurrentStep"),
		@Result(property = "createUser", column = "CreateUser"),
		@Result(property = "createDate", column = "CreateDate"),
		@Result(property = "lastUpdUser", column = "LastUpdUser"),
		@Result(property = "lastUpdDate", column = "LastUpdDate"),
		@Result(property = "requestDate", column = "RequestDate"),
		@Result(property = "urgentFlag", column = "UrgentFlag"),
		@Result(property = "totalAmt", column = "TotalAmt"),
		@Result(property = "totalAmtUsd", column = "TotalAmt_USD"),
		@Result(property = "justification", column = "Justification"),
		@Result(property = "poLoc", column = "POLoc"),
		@Result(property = "shipToLoc", column = "ShipToLoc"),
		@Result(property = "shipToLocAdd1", column = "ShipToLoc_Add1"),
		@Result(property = "shipToLocAdd2", column = "ShipToLoc_Add2"),
		@Result(property = "shipToLocAdd3", column = "ShipToLoc_Add3"),
		@Result(property = "shipToLocAdd4", column = "ShipToLoc_Add4"),
		@Result(property = "shipToLocAdd5", column = "ShipToLoc_Add5"),
		@Result(property = "shipToLocName", column = "ShipToLoc_Name"),
		@Result(property = "shipToLocCity", column = "ShipToLocCity"),
		@Result(property = "shipToLocState", column = "ShipToLocState"),
		@Result(property = "shipToLocZip", column = "ShipToLocZip"),
		@Result(property = "termsCode", column = "TermsCode"),
		@Result(property = "createSource", column = "CreateSource"),
		@Result(property = "afterTheFactFlag", column = "AfterTheFactFlag"),
		@Result(property = "sourceId", column = "SourceID"),
		@Result(property = "budgetId", column = "BudgetID"),
		@Result(property = "capexUsd", column = "Capex_USD"),
		@Result(property = "opexUsd", column = "Opex_USD"),
		@Result(property = "gspStaff", column = "GSPStaff"),
		@Result(property = "gspFlag", column = "GSPFlag"),
	})
	@Select("SELECT * FROM tblPCReqHeader WHERE ID = #{id}")
	PCReqHeader getPCReqHeader(Integer id);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "reqId", column = "ReqID"),
		@Result(property = "lineNum", column = "LineNum"),
		@Result(property = "budgetItemId", column = "BudgetItemID"),
		@Result(property = "orderType", column = "OrderType"),
		@Result(property = "prevCostItemId", column = "PrevCostItemID"),
		@Result(property = "srNum", column = "SRNum"),
		@Result(property = "projectNum", column = "ProjectNum"),
		@Result(property = "costCat", column = "CostCat"),
		@Result(property = "costSubcat", column = "CostSubcat"),
		@Result(property = "nomenclate", column = "Nomenclate"),
		@Result(property = "reachCost", column = "ReachCost"),
		@Result(property = "itemCode", column = "ItemCode"),
		@Result(property = "description", column = "Description"),
		@Result(property = "uom", column = "UOM"),
		@Result(property = "unitCost", column = "UnitCost"),
		@Result(property = "quantity", column = "Quantity"),
		@Result(property = "evergreenFlag", column = "EvergreenFlag"),
		@Result(property = "billingPeriod", column = "BillingPeriod"),
		@Result(property = "termNoticeDay", column = "TermNoticeDay"),
		@Result(property = "startDate", column = "StartDate"),
		@Result(property = "endDate", column = "EndDate"),
		@Result(property = "popId", column = "PopID"),
		@Result(property = "aendAddr", column = "AendAddr"),
		@Result(property = "bendAddr", column = "BendAddr"),
		@Result(property = "glCode", column = "GLCode"),
		@Result(property = "ccc", column = "CCC"),
		@Result(property = "woNum", column = "WONum"),
		@Result(property = "vendorDate", column = "VendorDate"),
		@Result(property = "make", column = "Make"),
		@Result(property = "modelNum", column = "ModelNum"),
		@Result(property = "partNum", column = "PartNum"),
		@Result(property = "prevPrLineId", column = "PrevPRLineID"),
		@Result(property = "budgetType", column = "BudgetType"),
		@Result(property = "popIdBend", column = "PopID_Bend"),
		@Result(property = "bandwidth", column = "Bandwidth"),
		@Result(property = "bandwidthByMi", column = "Bandwidth_byMI"),
		@Result(property = "halfCircuit", column = "HalfCircuit"),
		@Result(property = "isProtected", column = "Protected"),
		@Result(property = "miuPointUnit", column = "MiuPointUnit"),
		@Result(property = "miuPointAmt", column = "MiuPointAmt"),
		@Result(property = "costNature", column = "CostNature"),
		@Result(property = "costSaving", column = "CostSaving"),
		@Result(property = "productCode", column = "ProductCode"),
	})
	@Select("SELECT * FROM tblPCReqDetail WHERE ID = #{id}")
	PCReqDetail getPCReqDetail(Integer id);

	@Update("UPDATE tblPCReceipts R LEFT OUTER JOIN tblISMatchReceipt MR ON R.ID = MR.ReceiptID SET R.ConfirmFlag = 0 WHERE R.CostItemID = #{costItemId} AND MR.ID IS NULL AND R.DateFrom > #{date}")
	void unconfirmReceiptNotYetMatched(Integer costItemId, Date date);

	@Update("UPDATE tblPCReceipts T1, (SELECT R.ID, SUM(MR.MatchQty) MatchedSum FROM tblPCReceipts R, tblISMatchReceipt MR WHERE R.ID = MR.ReceiptID AND R.CostItemID = #{costItemId} GROUP BY R.ID) T2 SET T1.ReceiveQty = T2.MatchedSum WHERE T1.ID = T2.ID AND T1.ConfirmFlag = 1 AND T1.DateFrom <= #{date} AND T1.DateTo >= #{date}")
	void proRataReceivingQty(Integer costItemId, Date date);

	@Select("SELECT IFNULL(SUM(ReceiveQty),0) FROM tblPCReceipts WHERE CostItemID = #{costItemId} AND DateTo < #{date}")
	BigDecimal getRecevingQtyBeforeCurrentPeriod(Integer costItemId, Date date);

	@Update("UPDATE tblPCReceipts SET ReceiveQty = #{qty} WHERE CostItemID = #{costItemId} AND ConfirmFlag = 1 AND DateFrom <= #{date} AND DateTo >= #{date}")
	void updateRemainingReceivingQty(BigDecimal qty, Integer costItemId, Date date);

	@Select("SELECT PrevCostItemID FROM tblPCReqDetail WHERE ReqID = #{prId} AND PrevCostItemID > 0")
	List<Integer> getPrevCostItemIds(Integer prId);

	@Update("UPDATE tblPCCostItem SET OccupyFlag = 1 WHERE ID = #{costItemId}")
    void updateCostItemOccupyFlag(Integer costItemId);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "costItemId", column = "CostItemID"),
		@Result(property = "receiveDate", column = "ReceiveDate"),
		@Result(property = "receiveQty", column = "ReceiveQty"),
		@Result(property = "dateFrom", column = "DateFrom"),
		@Result(property = "dateTo", column = "DateTo"),
		@Result(property = "confirmFlag", column = "ConfirmFlag"),
		@Result(property = "matchedQty", column = "MatchedQty"),
	})
	@Select("SELECT R.*, SUM(MR.MatchQty) MatchedQty FROM tblPCReceipts R, tblISMatchReceipt MR WHERE R.ID = MR.ReceiptID AND R.CostItemID = #{costItemId} GROUP BY R.ID, R.ReceiveQty HAVING SUM(MR.MatchQty) > R.ReceiveQty")
	List<InsightPcReceipts> getOverMatchedReceipts(Integer costItemId);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "costItemId", column = "CostItemID"),
		@Result(property = "receiveDate", column = "ReceiveDate"),
		@Result(property = "receiveQty", column = "ReceiveQty"),
		@Result(property = "dateFrom", column = "DateFrom"),
		@Result(property = "dateTo", column = "DateTo"),
		@Result(property = "confirmFlag", column = "ConfirmFlag"),
		@Result(property = "matchedQty", column = "MatchedQty"),
	})
	@Select("SELECT R.*, IFNULL(SUM(MR.MatchQty),0) MatchedQty FROM tblPCReceipts R LEFT OUTER JOIN tblISMatchReceipt MR ON R.ID = MR.ReceiptID WHERE R.CostItemID = #{costItemId} AND ConfirmFlag = 1 GROUP BY R.ID")
	List<InsightPcReceipts> getReceiptsWithMatchedQty(Integer costItemId);

	@Update("UPDATE tblPCReceipts SET ReceiveQty = #{quantity} WHERE id = #{receiptId} LIMIT 1")
	void updateReceiptQuantity(@Param("receiptId") Integer receiptId, @Param("quantity") BigDecimal quantity);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "identifier", column = "Identifier"),
			@Result(property = "originalCostItemId", column = "OriginalCostItemID"),
			@Result(property = "parentCostItemId", column = "ParentCostItemID"),
			@Result(property = "childCostItemId", column = "ChildCostItemID"),
			@Result(property = "startDate", column = "StartDate"),
			@Result(property = "endDate", column = "EndDate"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "termDate", column = "TermDate"),
	})
	@Select("<script>SELECT * FROM tblPCSupCntNovParentChild WHERE Identifier = #{identifier} ORDER BY OriginalCostItemID, StartDate</script>")
	List<InsightPcSupCntNovParentChild> getParentChild(String identifier);

}
