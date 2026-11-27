package com.pccwglobal.epicor.proxy.jdbc.mapper;

import com.pccwglobal.epicor.proxy.vo.insight.ActionUserEmail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCostTermRequest;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestHeader;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CostTerminationMapper {

    @Update("UPDATE tblPCTermReq SET PONum = #{poNum} WHERE ID = #{id}")
    void updatePONumById(String poNum, Integer id);

    @Insert("INSERT INTO tblPCEventLog ( LevelInd, ReferenceID, LogDate, LogUser, DocType, Action, Description, Attachment ) " +
            "VALUES ('TermHeader', #{id}, NOW(), #{user}, 'STATUS', 'POCREATE', #{message}, NULL)")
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
            @Result(property = "vendorCode", column = "VendorCode"),
            @Result(property = "unitCost", column = "UnitCost"),
            @Result(property = "quantity", column = "Quantity"),
            @Result(property = "itemCode", column = "ItemCode"),
            @Result(property = "srNum", column = "SRNum"),
            @Result(property = "projectNum", column = "ProjectNum"),
            @Result(property = "description", column = "Description"),
    })
    @Select("SELECT ct.id, ci.SignedCo, ci.CostType, ct.PONum, ct.CurrentStep, ct.Currency, ct.ExRate_USD, ct.POLoc, " +
            "ct.ShipToLoc, ct.ShipToLoc_Add1, ct.ShipToLoc_Add2, ct.ShipToLoc_Add3, ct.ShipToLoc_Add4, ct.ShipToLoc_Add5, " +
            "ci.VendorCode, ct.UnitCost, ct.Quantity, ci.ItemCode, " +
            "ci.SRNum, ci.ProjectNum, ct.Description " +
            "FROM tblPCTermReq ct left join tblPCCostItem ci on ct.PrevCostItemID = ci.ID WHERE ct.ID = #{id}")
    InsightCostTermRequest getHeader(Integer id);
}
