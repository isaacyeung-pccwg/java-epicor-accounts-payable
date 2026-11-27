package com.pccwglobal.epicor.proxy.jdbc.mapper;

import com.pccwglobal.epicor.proxy.vo.insight.*;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface PurchaseRequestMapper {

    @Update("UPDATE tblPCReqHeader SET PONum = #{poNum} WHERE ID = #{id}")
    void updatePONumById(String poNum, Integer id);

    @Insert("INSERT INTO tblPCEventLog ( LevelInd, ReferenceID, LogDate, LogUser, DocType, Action, Description, Attachment ) " +
            "VALUES ('ReqHeader', #{id}, NOW(), #{user}, 'STATUS', 'POCREATE', #{message}, NULL)")
    void insertEventLog(Integer id, String user, String message);

    @Results({
            @Result(property = "id", column = "ID"),
            @Result(property = "signedCo", column = "SignedCo"),
            @Result(property = "costType", column = "CostType"),
            @Result(property = "poNum", column = "PONum"),
            @Result(property = "currentStep", column = "CurrentStep"),
            @Result(property = "currency", column = "Currency"),
            @Result(property = "exRateUsd", column = "ExRate_USD"),
            @Result(property = "poLoc", column = "POLoc"),
            @Result(property = "shipToLoc", column = "ShipToLoc"),
            @Result(property = "shipToLocAddr1", column = "ShipToLoc_Add1"),
            @Result(property = "shipToLocAddr2", column = "ShipToLoc_Add2"),
            @Result(property = "shipToLocAddr3", column = "ShipToLoc_Add3"),
            @Result(property = "shipToLocAddr4", column = "ShipToLoc_Add4"),
            @Result(property = "shipToLocAddr5", column = "ShipToLoc_Add5"),
            @Result(property = "shipToLocCity", column = "ShipToLocCity"),
            @Result(property = "shipToLocState", column = "ShipToLocState"),
            @Result(property = "shipToLocZip", column = "ShipToLocZip"),
            @Result(property = "termsCode", column = "TermsCode"),
            @Result(property = "vendorCode", column = "VendorCode"),
    })
    @Select("SELECT * FROM tblPCReqHeader WHERE ID = #{id}")
    InsightPurchaseRequestHeader getHeader(Integer id);

    @Results({
            @Result(property = "id", column = "ID"),
            @Result(property = "reqId", column = "ReqID"),
            @Result(property = "lineNum", column = "LineNum"),
            @Result(property = "itemCode", column = "ItemCode"),
            @Result(property = "description", column = "Description"),
            @Result(property = "partNum", column = "PartNum"),
            @Result(property = "unitCost", column = "UnitCost"),
            @Result(property = "quantity", column = "Quantity"),
            @Result(property = "prevCostItemId", column = "PrevCostItemID"),
            @Result(property = "orderType", column = "OrderType"),
    })
    @Select("SELECT * FROM tblPCReqDetail WHERE ReqID = #{prId} order by ID")
    List<InsightPurchaseRequestDetail> getDetails(Integer prId);

    @Results({
            @Result(property = "sequence", column = "Sequence"),
            @Result(property = "email", column = "Email"),
    })
    @Select("select distinct a.Sequence, s.Email from tblPCActFlow a join tblStaffInfo s on a.ActionUser = s.LoginName" +
            "where LevelInd = 'PRReq' and Sequence IN (2, 3) and ReferenceID = #{prId}" +
            "order by a.Sequence")
    List<ActionUserEmail> getPRActionUserEmails(Integer prId);

    
    @Insert("insert into tblPCReqHeader (ID, ProjectID, SignedCo, CostType, VendorType, VendorCode, Description, POFlag, Currency," +
            "ExRate_USD, PONum, POLineNum, LISPONum, PODate, VendorName, ReqStatus, CurrentStep," +
            "CreateUser, CreateDate, LastUpdUser, LastUpdDate, RequestDate, UrgentFlag, TotalAmt," +
            "TotalAmt_USD, Justification, POLoc, ShipToLoc, ShipToLoc_Add1, ShipToLoc_Add2," +
            "ShipToLoc_Add3, ShipToLoc_Add4, ShipToLoc_Add5, ShipToLoc_Name, ShipToLoc_City," +
            "ShipToLoc_State, ShipToLoc_Zip, TermsCode, CreateSource, AfterTheFactFlag, SourceID," +
            "BudgetID, Capex_USD, Opex_USD, GSPStaff, GSPFlag)" +
            "values (#{h.id}, #{h.projectId}, #{h.signedCo}, #{h.costType}, #{h.vendorType}, #{h.vendorCode}, #{h.description}, #{h.poFlag}, #{h.currency}, " +
            "#{h.exRateUsd}, #{h.poNum}, #{h.poLineNum}, #{h.lispoNum}, #{h.poDate}, #{h.vendorName}, #{h.reqStatus}, #{h.currentStep}, " +
            "#{h.createUser}, #{h.createDate}, #{h.lastUpdUser}, #{h.lastUpdDate}, #{h.requestDate}, #{h.urgentFlag}, #{h.totalAmt}, " +
            "#{h.totalAmtUsd}, #{h.justification}, #{h.poLoc}, #{h.shipToLoc}, #{h.shipToLocAdd1}, #{h.shipToLocAdd2}, " +
            "#{h.shipToLocAdd3}, #{h.shipToLocAdd4}, #{h.shipToLocAdd5}, #{h.shipToLocName}, #{h.shipToLocCity}, "+
            "#{h.shipToLocState}, #{h.shipToLocZip}, #{h.termsCode}, #{h.createSource}, #{h.afterTheFactFlag}, #{h.sourceId}, " +
            "#{h.budgetId}, #{h.capexUsd}, #{h.opexUsd}, #{h.gspStaff}, #{h.gspFlag})")
    Integer createPurchaseRequestHeader(@Param("h") PCReqHeader header);

    @Insert("<script>insert into tblPCReqDetail (ID, ReqID, LineNum, BudgetItemID, OrderType, PrevCostItemID, SRNum, ProjectNum, " +
            "CostCat, CostSubcat, Nomenclate, ReachCost, ItemCode, Description, UOM, UnitCost, Quantity, EvergreenFlag, " +
            "BillingPeriod, TermNoticeDay, StartDate, EndDate, PopID, AendAddr, BendAddr, GLCode, CCC, WONum, VendorDate, " +
            "Make, ModelNum, PartNum, PrevPRLineID, BudgetType, PopID_Bend, Bandwidth, Bandwidth_byMI, HalfCircuit, Protected, " +
            "MiuPointUnit, MiuPointAmt, CostNature, CostSaving, ProductCode) " +
            "values (#{d.id}, #{d.reqId}, #{d.lineNum}, #{d.budgetItemId}, #{d.orderType}, #{d.prevCostItemId}, #{d.srNum}, #{d.projectNum}, " +
            "#{d.costCat}, #{d.costSubcat}, #{d.nomenclate}, #{d.reachCost}, #{d.itemCode}, #{d.description}, #{d.uom}, #{d.unitCost}, #{d.quantity}, #{d.evergreenFlag}, " +
            "#{d.billingPeriod}, #{d.termNoticeDay}, " +
            "<choose><when test='d.startDate != null'>#{d.startDate}</when><otherwise>'0000-00-00'</otherwise></choose>, " +
            "<choose><when test='d.endDate != null'>#{d.endDate}</when><otherwise>'0000-00-00'</otherwise></choose>, " +
            "#{d.popId}, #{d.aendAddr}, #{d.bendAddr}, #{d.glCode}, #{d.ccc}, #{d.woNum}, " +
            "<choose><when test='d.vendorDate != null'>#{d.vendorDate}</when><otherwise>'0000-00-00'</otherwise></choose>, " +
            "#{d.make}, #{d.modelNum}, #{d.partNum}, #{d.prevPrLineId}, #{d.budgetType}, #{d.popIdBend}, #{d.bandwidth}, #{d.bandwidthByMi}, #{d.halfCircuit}, #{d.isProtected}, " +
            "#{d.miuPointUnit}, #{d.miuPointAmt}, #{d.costNature}, #{d.costSaving}, #{d.productCode})</script>")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void createPurchaseRequestDetail(@Param("d") PCReqDetail detail);

    @Insert("INSERT INTO tblPCActFlow (LevelInd, ReferenceID, Sequence, Role, ActionUser, StatusName) " +
        "VALUES ('PRReq', #{reqId}, '1', 'Requester', #{user}, 'Saved'), " +
        "('PRReq', #{reqId}, '2', 'Buyer', #{user}, 'Awaiting Verification'), " +
        "('PRReq', #{reqId}, '3', 'Approver', #{user}, 'Awaiting Approval'), " +
        "('PRReq', #{reqId}, '4', 'Buyer', #{user}, 'Awaiting Processing'), " +
        "('PRReq', #{reqId}, '5', '', '', 'Processed'), " +
        "('PRReq', #{reqId}, '6', 'Buyer2', '', 'Awaiting 2nd Processor Verification')," +
        "('PRReq', #{reqId}, '14', 'Approver1', '', 'Awaiting 1st Approver Approval')"
    )
    void createPCActFlows(@Param("reqId") Integer reqId, @Param("user") String user);

    @Insert({
        "INSERT INTO tblPCEventLog ( LevelInd, ReferenceID, LogDate, LogUser, DocType, Action, Description ) ",
        " VALUES ( 'ReqHeader', #{reqId}, NOW(), #{user}, 'STATUS', 'Process', 'Generated by API' ) ",
    })
    void createPCEventLogs(@Param("reqId") Integer reqId, @Param("user") String user);

    @Select({
            "SELECT GLCode FROM tblRefGLCode WHERE CodeType = 'CostCat' AND Ref1 = #{budgetType} AND Ref2 = #{costType} and Ref3 = #{costCat} and Ref4 = #{costSubcat} and Ref5 = #{signedCo}",
            " UNION ",
            "SELECT GLCode FROM tblRefGLCode WHERE CodeType = 'CostCat' AND Ref1 = #{budgetType} AND Ref2 = #{costType} and Ref3 = #{costCat} and Ref4 = #{costSubcat}",
            " UNION ",
            "SELECT GLCode FROM tblRefGLCode WHERE CodeType = 'CostCat' AND Ref1 = #{budgetType} AND Ref2 = #{costType} and Ref3 = #{costCat} and Ref4 = ''",
            " UNION ",
            "SELECT GLCode FROM tblRefGLCode WHERE CodeType = 'CostCat' AND Ref1 = #{budgetType} AND Ref2 = #{costType} and Ref3 = '' and Ref4 = ''",
            " UNION ",
            "SELECT GLCode FROM tblRefGLCode WHERE CodeType = 'CostCat' AND Ref1 = #{budgetType} AND Ref2 = '' and Ref3 = '' and Ref4 = ''"
    })
    List<String> getGlCodeByCostType(
            @Param("budgetType") String budgetType, 
            @Param("costType") String costType,
            @Param("costCat") String costCat,
            @Param("costSubcat") String costSubcat,
            @Param("signedCo") String reqId);

    @Select({
            "select CapexGLCode, OpexGLCode " +
            "from tblPCReqProduct cs " +
            "inner join tblProduct p on p.ID = cs.ProductID and p.active = 1 " +
            "where cs.active = 1 and p.ID_for_Epicor = #{productCode} limit 1 "
    })
    @Results({
            @Result(property = "capexGLCode", column = "CapexGLCode"),
            @Result(property = "opexGLCode", column = "OpexGLCode"),
    })
    ProductCodeGlCode getGlCodeByProductCode(@Param("productCode") String productCode);

    @Select({
            "select distinct p.ID_for_Epicor from tblSale as s join tblProduct p on s.ProductID = p.ID where s.ID = #{srId} limit 1"
    })
    String getGlCodeBySRNum(@Param("srId") Integer srId);

    @Select(
            "select count(*) from tblGenericCode where CodeType = 'PRCheck' and CodeCat = 'POHandShake' and Sequence = '99' and Description like #{costType}"
    )
    Integer getPOHandshakeConfigCount(@Param("costType") String costType);

    @Update("UPDATE tblPCReqHeader SET PODate = NOW() WHERE ID = #{id}")
    void updatePODateById(Integer id);


    @Select("select EpicorCode, CoName, vendor_type from tblVendor where EpicorCode = #{vendorCode}")
    @Results({
            @Result(property = "epicorCode", column = "EpicorCode"),
            @Result(property = "name", column = "CoName"),
            @Result(property = "type", column = "vendor_type"),
    })
    InsightVendorInfo getVendorInfoByVendorCode(@Param("vendorCode") String vendorCode);

//    @Select("SELECT COUNT(*) FROM tblGenericCode WHERE CodeType = 'CostType' AND ActiveFlag = 1 AND CodeValue = #{costType}")
//    Integer getCostTypeCount(@Param("costType") String costType);
//
//    @Select("SELECT CodeValue, Description FROM tblGenericCode WHERE CodeType = 'CostSubcat' AND CodeCat = #{costType} AND ActiveFlag = 1 AND CodeSubcat = #{} ORDER BY Sequence")
//    Integer getCostCatCount(@Param("costType") String costType, @Param("costCat") String costCat);
//
//    @Select("SELECT CodeValue, Description FROM tblGenericCode WHERE CodeType = 'CostSubcat' AND CodeCat = #{costCat} AND ActiveFlag = 1 AND CodeSubcat = #{costSubcat} ORDER BY Sequence")
//    Integer getCostSubCatCount(@Param("costCat") String costCat, @Param("costSubcat") String costSubcat);

    @Update("update tblPCCostItem ci join tblPCReqDetail d on ci.ID = d.PrevCostItemID set ci.OccupyFlag = 1 where d.ReqID = #{prId}")
    void updatePrevCostItemOccupyFlag(@Param("prId") Integer prId);

    @Update("UPDATE tblPCReqDetail d LEFT JOIN tblPCReqDetail p ON d.PrevPRLineID = p.LineNum " +
            "LEFT JOIN tblPCCostItem c ON p.ID = c.ReqDetailID " +
            "SET d.PrevCostItemID = c.ID WHERE d.ReqID = #{prId} AND p.ReqID = #{prId}")
    Integer updatePrevCostItemIdByPrId(@Param("prId") Integer prId);

    @Select("SELECT COUNT(*) FROM tblPCReqDetail A, tblPCCostItem B WHERE A.ID = B.ReqDetailID AND A.ReqID = #{prId}")
    Integer getGeneratedCostItemCount(@Param("prId") Integer prId);
    
    @Select("SELECT d.OrderType, d.LineNum, d.UOM, c.ID, c.ReqDetailID, c.PONum, c.Description, c.UnitCost, c.Quantity, c.PrevID, " +
            "c.ItemCode, c.Make, c.ModelNum, c.PartNum, c.SerialNum, c.ReadyDate, c.StartDate, c.EndDate, c.VendorDocNum, " +
            "c.VendorCircuitID, c.ItemStatus, c.PONum " +
            "FROM tblPCReqHeader h " +
            "INNER JOIN tblPCReqDetail d ON h.ID = d.ReqID " +
            "INNER JOIN tblPCCostItem c ON d.ID = c.ReqDetailID " +
            "WHERE h.ID = #{prId} and (d.PrevPRLineID = 0 or d.PrevPRLineID = '') ORDER BY d.LineNum")
    @Results({
            @Result(property = "ciId", column = "ID"),
            @Result(property = "reqDetailId", column = "ReqDetailID"),
            @Result(property = "poNum", column = "PONum"),
            @Result(property = "itemCode", column = "ItemCode"),
            @Result(property = "make", column = "Make"),
            @Result(property = "modelNum", column = "ModelNum"),
            @Result(property = "partNum", column = "PartNum"),
            @Result(property = "serialNum", column = "SerialNum"),
            @Result(property = "startDate", column = "StartDate"),
            @Result(property = "endDate", column = "EndDate"),
            @Result(property = "vendorCircuitId", column = "VendorCircuitID"),
            @Result(property = "vendorDocNum", column = "VendorDocNum"),
            @Result(property = "pccwgServiceId", column = "PCCWGServiceID"),
            @Result(property = "termDate", column = "TermDate"),
            @Result(property = "receiveQty", column = "Quantity"),
            @Result(property = "readyDate", column = "ReadyDate"),
            @Result(property = "orderType", column = "OrderType"),
            @Result(property = "prevId", column = "PrevID"),
    })
    List<InsightReceiveDetail> getPRReceiveDetails(@Param("prId") Integer prId);

    @Update("UPDATE tblPCReqSeq SET PseudoID = LAST_INSERT_ID(PseudoID+1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer getNextPRID(ReqSeq reqSeq);

	@Update("UPDATE tblPCReqSeq SET NormalID = LAST_INSERT_ID(NormalID+1)")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	Integer getNextPRNormalID(ReqSeq reqSeq);

}
