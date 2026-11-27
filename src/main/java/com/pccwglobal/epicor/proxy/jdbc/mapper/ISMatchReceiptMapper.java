package com.pccwglobal.epicor.proxy.jdbc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

@Mapper
public interface ISMatchReceiptMapper {


    @Select("SELECT MAX(r.DateTo) AS 'MaxDateTo' " +
            "FROM tblISMatchReceipt m " +
            "INNER JOIN tblPCReceipts r ON r.ID = m.ReceiptID " +
            "AND r.CostItemID = #{ciId} " +
            "WHERE m.MatchQty > 0")
    Date getMaxPaidDateToByCIID(@Param("ciId") Integer ciId);
}
