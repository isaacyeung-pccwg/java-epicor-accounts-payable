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

import com.pccwglobal.epicor.proxy.vo.insight.InsightCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;
import com.pccwglobal.epicor.proxy.vo.insight.ReceiptLog;
import org.springframework.security.core.parameters.P;

@Mapper
public interface CostItemMapper {
    @Select("select id from tblPCCostItem where ReqDetailID IN(select ID from tblPCReqDetail where ReqID = #{prId} and OrderType = 'CONTINUE')")
    List<Integer> getContinueCostItemIdsByPrId(@Param("prId") Integer prId);
    
    @Select("select id from tblPCCostItem where ReqDetailID IN(select D.ID from tblPCReqDetail D INNER JOIN tblPCReqHeader H ON D.ReqID = H.ID AND H.CostType = 'HR' where ReqID = #{prId})")
    List<Integer> getHRCostItemIdsByPrId(@Param("prId") Integer prId);    

    @Select("SELECT oldCI.SerialNum FROM tblPCCostItem oldCI,tblPCCostItem newCI,tblPCReqDetail d WHERE newCI.ReqDetailID = d.id and d.PrevCostItemID = oldCI.id and newCI.id = #{ciId}")
    String getOldCostItemSerialNumByNewCostItemId(@Param("ciId") Integer ciId);

    @Update("UPDATE tblPCCostItem SET PONum = #{poNum}, PODate = NOW(), SerialNum = #{serialNum} WHERE id = #{ciId}")
    Integer updateCostItemPoNum(@Param("ciId") Integer ciId, @Param("poNum") String poNum, @Param("serialNum") String serialNum);

	@Update("UPDATE tblPCCostItem SET ItemStatus = #{status}, TermDate = #{termDate} WHERE id = #{ciId}")
	void updateCostItemInfos(@Param("ciId") Integer ciId, @Param("status") String status, @Param("termDate") Date termDate);

	@Update("UPDATE tblPCCostItem SET ReadyDate = #{readyDate}, RecvStartDate = #{recvStartDate}, FirstReceiveDate = #{recvStartDate}, VendorDocNum = #{vendorDocNum}, VendorCircuitID = #{vendorCircuitId}, PCCWGServiceID = #{pccwgServiceId}, SerialNum = #{serialNum}, PrevID_TermDate = #{prevId_termDate}, StartDate = #{startDate} WHERE id = #{ciId}")
	void updateCostItemInfos2(@Param("ciId") Integer ciId, @Param("readyDate") Date readyDate, @Param("recvStartDate") Date recvStartDate, @Param("vendorDocNum") String vendorDocNum, @Param("vendorCircuitId") String vendorCircuitId, @Param("pccwgServiceId") String pccwgServiceId, @Param("serialNum") String serialNum, @Param("prevId_termDate") Date prevId_termDate, @Param("startDate") Date startDate);

	@Update("UPDATE tblPCCostItem SET ItemStatus = #{status} WHERE id = #{ciId}")
	void updateCostItemStatus(@Param("ciId") Integer ciId, @Param("status") String status);

	@Update("UPDATE tblPCCostItem SET Quantity = #{qty}, StartDate = #{startDate} WHERE id = #{ciId}")
	void updateCostItemQuantityStartDate(@Param("ciId") Integer ciId, @Param("qty") BigDecimal qty, @Param("startDate") Date startDate);

    //Created by Continue BR:".$brid."
    @Update("INSERT INTO tblPCEventLog SET LevelInd = 'CostItem', ReferenceID = #{ciId}, LogDate = NOW(), LogUser = 'insight', DocType = 'AddInfo', Description = #{desc}")
    Integer createCostItemCreatedByContinueBREventLog(@Param("ciId") Integer ciId, @Param("desc") String desc);

    @Update("INSERT INTO tblPCCostItem (ReqDetailID, BudgetItemID, SignedCo,PrevID,VendorType,VendorCode,SRNum,ProjectNum,CostType,CostCat,CostSubcat,Nomenclate,ReachCost,POFlag,PONum,POLineNum,LISPONum,PODate,VendorContact,ItemCode,Description,UOM,Currency,UnitCost,Quantity,USDAmount,EvergreenFlag,BillingPeriod,TermNoticeDay,StartDate,EndDate,PopID,AendAddr,BendAddr,GLCode,CCC,WONum,ItemStatus,OccupyFlag,RequestUser,CreateUser,CreateDate,LastUpdUser,LastUpdDate,Make,ModelNum,PartNum,BudgetType,PopID_Bend,Bandwidth,Bandwidth_byMI,HalfCircuit,Protected,MiuPointUnit,MiuPointAmt,CostNature) " +
            "select tblPCReqDetail.ID, BudgetItemID, SignedCo,PrevCostItemID,VendorType, VendorCode,SRNum,ProjectNum,CostType, CostCat,CostSubcat,Nomenclate,ReachCost,POFlag,PONum,LineNum,LISPONum,PODate,VendorName,ItemCode,tblPCReqDetail.Description,UOM,Currency,UnitCost,Quantity,round(round(Quantity*UnitCost,2)*ExRate_USD,2),EvergreenFlag,BillingPeriod,TermNoticeDay,StartDate,EndDate,PopID,AendAddr,BendAddr, GLCode,CCC,WONum,'Ordered','0','api',CreateUser,CreateDate,LastUpdUser,LastUpdDate,Make,ModelNum,PartNum,BudgetType,PopID_Bend,Bandwidth,Bandwidth_byMI,HalfCircuit,Protected,MiuPointUnit,MiuPointAmt,CostNature " +
            "from tblPCReqDetail left join tblPCReqHeader on ReqID = tblPCReqHeader.ID where tblPCReqHeader.ID = #{prId}")
    void createCostItemByPrId(@Param("prId") Integer prId);

    @Update("update tblPCCostItem set PrevID = #{ciId} where ReqDetailID = #{detailId} ")
    Integer updateCostItemPrevId(@Param("ciId") Integer ciId, @Param("detailId") Integer detailId);

    @Select("select * from tblPCCostItem where ID = #{ciId}")
    @Results({
            @Result(property = "id", column = "ID"),
            @Result(property = "vendorCircuitId", column = "VendorCircuitID"),
            @Result(property = "vendorDocNum", column = "VendorDocNum"),
            @Result(property = "pccwgServiceId", column = "PCCWGServiceID"),
            @Result(property = "firstReceiveQty", column = "FirstReceiveQty"),
            @Result(property = "totalReceiveQty", column = "TotalReceiveQty"),
            @Result(property = "billingPeriod", column = "BillingPeriod"),
            @Result(property = "signedCo", column = "SignedCo"),
            @Result(property = "poNum", column = "PONum"),
            @Result(property = "poLineNum", column = "POLineNum"),
            @Result(property = "quantity", column = "Quantity"),
            @Result(property = "itemStatus", column = "ItemStatus"),
            @Result(property = "reqDetailId", column = "ReqDetailID"),
			@Result(property = "budgetItemId", column = "BudgetItemID"),
			@Result(property = "prevId", column = "PrevID"),
			@Result(property = "vendorType", column = "VendorType"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "srNum", column = "SRNum"),
			@Result(property = "projectNum", column = "ProjectNum"),
			@Result(property = "costType", column = "CostType"),
			@Result(property = "costCat", column = "CostCat"),
			@Result(property = "costSubcat", column = "CostSubcat"),
			@Result(property = "reachCost", column = "ReachCost"),
			@Result(property = "poFlag", column = "POFlag"),
			@Result(property = "poMatchQty", column = "POMatchQty"),
			@Result(property = "lispoNum", column = "LISPONum"),
			@Result(property = "poDate", column = "PODate"),
			@Result(property = "vendorContact", column = "VendorContact"),
			@Result(property = "itemCode", column = "ItemCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "uom", column = "UOM"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "usdAmount", column = "USDAmount"),
			@Result(property = "usdMonthlyCost", column = "USDMonthlyCost"),
			@Result(property = "evergreenFlag", column = "EvergreenFlag"),
			@Result(property = "termNoticeDay", column = "TermNoticeDay"),
			@Result(property = "readyDate", column = "ReadyDate"),
			@Result(property = "startDate", column = "StartDate"),
			@Result(property = "endDate", column = "EndDate"),
			@Result(property = "recvStartDate", column = "RecvStartDate"),
			@Result(property = "recvEndDate", column = "RecvEndDate"),
			@Result(property = "popID", column = "PopID"),
			@Result(property = "aendAddr", column = "AendAddr"),
			@Result(property = "bendAddr", column = "BendAddr"),
			@Result(property = "glCode", column = "GLCode"),
			@Result(property = "ccc", column = "CCC"),
			@Result(property = "woNum", column = "WONum"),
			@Result(property = "firstReceiveDate", column = "FirstReceiveDate"),
			@Result(property = "nextReceiveDate", column = "NextReceiveDate"),
			@Result(property = "occupyFlag", column = "OccupyFlag"),
			@Result(property = "requestUser", column = "RequestUser"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "createDate", column = "CreateDate"),
			@Result(property = "lastUpdUser", column = "LastUpdUser"),
			@Result(property = "lastUpdDate", column = "LastUpdDate"),
			@Result(property = "nomenclate", column = "Nomenclate"),
			@Result(property = "termDate", column = "TermDate"),
			@Result(property = "make", column = "Make"),
			@Result(property = "modelNum", column = "ModelNum"),
			@Result(property = "partNum", column = "PartNum"),
			@Result(property = "serialNum", column = "SerialNum"),
			@Result(property = "termReqID", column = "TermReqID"),
			@Result(property = "prevIDTermDate", column = "PrevID_TermDate"),
			@Result(property = "budgetType", column = "BudgetType"),
			@Result(property = "popIDBend", column = "PopID_Bend"),
			@Result(property = "bandwidth", column = "Bandwidth"),
			@Result(property = "bandwidthByMI", column = "Bandwidth_byMI"),
			@Result(property = "halfCircuit", column = "HalfCircuit"),
			@Result(property = "protect", column = "Protected"),
			@Result(property = "miuPointUnit", column = "MiuPointUnit"),
			@Result(property = "miuPointAmt", column = "MiuPointAmt"),
			@Result(property = "costNature", column = "CostNature"),
    })
    InsightCostItem getCostItemById(@Param("ciId") Integer ciId);

	@Select("SELECT SUM(MatchQty) FROM tblISMatchReceipt WHERE ReceiptID IN (SELECT ID FROM tblPCReceipts WHERE CostItemID = #{costItemId})")
	BigDecimal getCostItemMatchedQty(Integer costItemId);

	@Select("SELECT MAX(DateTo) FROM tblPCReceipts R, tblISMatchReceipt MR WHERE R.ID = MR.ReceiptID AND MR.MatchQty > 0 AND R.CostItemID = #{costItemId}")
	Date getMrcCostItemLastPaidDate(Integer costItemId);

	@Select("SELECT DATE_ADD(C.StartDate, INTERVAL CEIL(SUM(MR.MatchQty) * DATEDIFF(IFNULL(C.EndDate,MAX(R.DateTo)),C.StartDate) / C.Quantity) DAY) FROM tblPCCostItem C LEFT OUTER JOIN tblPCReceipts R ON C.ID = R.CostItemID LEFT OUTER JOIN tblISMatchReceipt MR ON R.ID = MR.ReceiptID WHERE C.ID = #{costItemId} GROUP BY C.ID")
	Date getNrcCostItemLastPaidDate(Integer costItemId);

    @Update("update tblPCCostItem SET VendorCircuitID = #{vendorCircuitId}, VendorDocNum = #{vendorDocNum}, PCCWGServiceID = #{pccwgServiceId} where ReqDetailID = #{detailId}")
    Integer updateCostItemVendorAndServiceByDetailId(@Param("detailId") Integer detailId,
                                           @Param("vendorCircuitId") String vendorCircuitId,
                                           @Param("vendorDocNum") String vendorDocNum,
                                           @Param("pccwgServiceId") String pccwgServiceId);
    @Select("SELECT s.CustomerID, s.SiteSerial, s.ServiceID, s.ServiceSerial " +
            "FROM tblPCCostItem c INNER JOIN tblSale s ON c.SRNum = s.ID " +
            "WHERE c.ID = #{ciId}")
    String getPCCWGServiceIdByCostItemId(@Param("ciId") Integer ciId);


    @Update("insert into tblPCReceipts (CostItemID, ReceiveDate, ReceiveQty, ConfirmDate, ConfirmFlag, HandshakeFlag, CreateDate, CreateUser, Datefrom, DateTo) values " +
            "(#{ciId}, #{receiveDate}, #{receiveQty}, NOW(), #{confirmFlag}, '0', NOW(), 'api', #{dateFrom}, #{dateTo})")
    void createReceiptLog(
            @Param("ciId") Integer ciId,
            @Param("receiveDate") Date receiveDate,
            @Param("receiveQty") BigDecimal receiveQty,
            @Param("dateFrom") Date dateFrom,
            @Param("dateTo") Date dateTo,
            @Param("confirmFlag") Integer confirmFlag
            );

	@Update({"<script>",
			"insert into tblPCReceipts (CostItemID, ReceiveDate, ReceiveQty, ConfirmDate, ConfirmFlag, HandshakeFlag, CreateDate, CreateUser, Datefrom, DateTo) values ",
			"<foreach collection='receiptLogs' item='r' index='i' open='(' separator = '),(' close=')' >#{r.ciId}, #{r.receiveDate}, #{r.receiveQty}, NOW(), #{r.confirmFlag}, '0', NOW(), 'api', #{r.dateFrom}, #{r.dateTo}</foreach>",
			"</script>"})
	void createReceiptLogs(@Param("receiptLogs") List<ReceiptLog> receiptLogs);

	@Select("SELECT COUNT(*) " +
			"FROM tblPCReceipts " +
			"WHERE CostItemID = #{ciId}")
	Integer getReceiptLogCount(@Param("ciId") Integer ciId);

    @Update("update tblPCCostItem set " +
            "ReadyDate = #{readyDate}, " +
            "StartDate = #{startDate}, " +
            "EndDate = #{endDate},  " +
            "FirstReceiveQty = #{firstReceiveQty}, " +
            "FirstReceiveDate = #{firstReceiveDate}, " +
            "TotalReceiveQty = #{firstReceiveQty},  " +
            "ItemStatus = 'Active', " +
            "Make = #{make}, " +
            "PartNum = #{partNum}, " +
            "ModelNum = #{modelNum}, " +
            "SerialNum = #{serialNum}, " +
            "PrevID_TermDate = #{termDate} where ID = #{ciId}")
    void updateCostItemFirstReceiveInfo(
            @Param("ciId") Integer ciId,
            @Param("readyDate") Date readyDate,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("firstReceiveQty") BigDecimal firstReceiveQty,
            @Param("firstReceiveDate") Date firstReceiveDate,
            @Param("make") String make,
            @Param("partNum") String partNum,
            @Param("modelNum") String modelNum,
            @Param("serialNum") String serialNum,
            @Param("termDate") Date termDate
    );

    @Update("update tblPCCostItem set " +
            "ReadyDate = #{readyDate}, " +
            "StartDate = #{startDate}, " +
            "EndDate = #{endDate}, " +
            "TotalReceiveQty = #{totalReceiveQty},  " +
            "ItemStatus = 'Active', " +
            "Make = #{make}, " +
            "PartNum = #{partNum}, " +
            "ModelNum = #{modelNum}, " +
            "SerialNum = #{serialNum}, " +
            "PrevID_TermDate = #{termDate} where ID = #{ciId}")
    void updateCostItemReceiveInfo(
            @Param("ciId") Integer ciId,
            @Param("readyDate") Date readyDate,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("totalReceiveQty") BigDecimal totalReceiveQty,
            @Param("make") String make,
            @Param("partNum") String partNum,
            @Param("modelNum") String modelNum,
            @Param("serialNum") String serialNum,
            @Param("termDate") Date termDate
    );

    @Update("UPDATE tblPCCostItem C SET C.TotalReceiveQty = (SELECT SUM(ReceiveQty) FROM tblPCReceipts WHERE CostItemID = C.ID and ConfirmFlag = 1) WHERE C.ID = #{ciId} LIMIT 1")
	void updateCostItemTotalReceiveQty(@Param("ciId") Integer ciId);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "costItemId", column = "CostItemID"),
		@Result(property = "receiveDate", column = "ReceiveDate"),
		@Result(property = "receiveQty", column = "ReceiveQty"),
		@Result(property = "dateFrom", column = "DateFrom"),
		@Result(property = "dateTo", column = "DateTo"),
		@Result(property = "confirmFlag", column = "ConfirmFlag"),
	})
	@Select("SELECT * FROM tblPCReceipts WHERE CostItemID IN (SELECT ID FROM tblPCCostItem WHERE ReqDetailID IN (SELECT ID FROM tblPCReqDetail WHERE ReqID = #{reqID})) ORDER BY ID")
	List<InsightPcReceipts> getReceiptsByReqID(Integer reqID);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "costItemId", column = "CostItemID"),
		@Result(property = "receiveDate", column = "ReceiveDate"),
		@Result(property = "receiveQty", column = "ReceiveQty"),
		@Result(property = "dateFrom", column = "DateFrom"),
		@Result(property = "dateTo", column = "DateTo"),
		@Result(property = "confirmFlag", column = "ConfirmFlag"),
		@Result(property = "itemCode", column = "ItemCode"),
		@Result(property = "unitCost", column = "UnitCost"),
	})
	@Select("SELECT R.*, C.ItemCode, C.UnitCost FROM tblPCReceipts R, tblPCCostItem C WHERE R.CostItemID = C.ID AND R.CostItemID IN (SELECT ID FROM tblPCCostItem WHERE ReqDetailID IN (SELECT ID FROM tblPCReqDetail WHERE ReqID = #{reqID})) AND YEAR(DateFrom) * 12 + MONTH(DateFrom) <= #{value} AND YEAR(DateTo) * 12 + MONTH(DateTo) >= #{value} ORDER BY ID")
	List<InsightPcReceipts> getReceiptsV2ByReqID(Integer reqID, int value);

	@Update("UPDATE tblPCCostItem set TermDate=#{termDate}, LastUpdDate = NOW(), LastUpdUser = #{updateUser}, ItemStatus = 'Terminated' WHERE ID = #{ciId}")
	void terminateCostItem(@Param("ciId") Integer ciId,
						   @Param("termDate") Date termDate,
						   @Param("updateUser") String updateUser);
	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiveDate", column = "ReceiveDate"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "confirmFlag", column = "ConfirmFlag"),
	})
	@Select("SELECT * FROM tblPCReceipts WHERE CostItemID = #{costItemId} order by DateFrom")
	List<InsightPcReceipts> getReceiptsByCostItemId(@Param("costItemId") Integer costItemId);

	@Update("UPDATE tblPCReceipts SET DateTo = #{dateTo}, ReceiveQty = #{quantity}, ConfirmFlag = 1 WHERE id = #{receiptId} LIMIT 1")
	void updateReceiptDateToAndQuantityAndConfirmFlag(@Param("receiptId") Integer receiptId,
													  @Param("dateTo") Date dateTo,
													  @Param("quantity") BigDecimal quantity);

	@Update("UPDATE tblPCReceipts SET ReceiveQty = 0 WHERE CostItemID = #{costItemId} and DateFrom > #{termDate}")
	void updateReceiptQtyAfterTermDate(@Param("costItemId") Integer costItemId, @Param("termDate") Date termDate);
}
