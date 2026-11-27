package com.pccwglobal.epicor.proxy.jdbc.mapper;

import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherHeader;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InsightECVoucherMapper {

    @Results({
            @Result(property = "id", column = "ID", id = true),
            @Result(property = "ecRefNo", column = "ECRefNo"),
            @Result(property = "applyDate", column = "ApplyDate"),
            @Result(property = "dueDate", column = "DueDate"),
            @Result(property = "invoiceDate", column = "InvoiceDate"),
            @Result(property = "vendorCode", column = "VendorCode"),
            @Result(property = "paymentCode", column = "PaymentCode"),
            @Result(property = "description", column = "Description"),
            @Result(property = "currencyCode", column = "CurrencyCode"),
            @Result(property = "company", column = "Company"),
            @Result(property = "isHandshaked", column = "IsHandshaked"),
            @Result(property = "invoiceNo", column = "InvoiceNo"),
            @Result(property = "createdBy", column = "CreatedBy"),
            @Result(property = "createdDate", column = "CreatedDate"),
            @Result(property = "updatedBy", column = "UpdatedBy"),
            @Result(property = "updatedDate", column = "UpdatedDate"),
            @Result(property = "handshakeDate", column = "HandshakeDate")
    })
    @Select("SELECT * FROM tblEpicorECVoucherHeader WHERE ECRefNo = #{ecRefNo}")
    InsightECVoucherHeader findByEcRefNo(String ecRefNo);

    @Results({
            @Result(property = "id", column = "ID", id = true),
            @Result(property = "headerId", column = "HeaderID"),
            @Result(property = "sequence", column = "Sequence"),
            @Result(property = "qtyOrdered", column = "QtyOrdered"),
            @Result(property = "unitPrice", column = "UnitPrice"),
            @Result(property = "glCode", column = "GLCode"),
            @Result(property = "description", column = "Description"),
            @Result(property = "createdBy", column = "CreatedBy"),
            @Result(property = "createdDate", column = "CreatedDate"),
            @Result(property = "updatedBy", column = "UpdatedBy"),
            @Result(property = "updatedDate", column = "UpdatedDate")
    })
    @Select("SELECT * FROM tblEpicorECVoucherDetail WHERE HeaderID = #{headerId}")
    List<InsightECVoucherDetail> findByHeaderId(Integer headerId);

    @Update("Update tblEpicorECVoucherHeader set isHandshaked = true, invoiceNo = #{invoiceNo}, updatedBy = 'AP', updatedDate = NOW(), handshakeDate = NOW() WHERE ECRefNo = #{ecRefNo}")
    Integer markAsHandshaked(String invoiceNo, String ecRefNo);

    @Select("SELECT CodeValue FROM tblGenericCode WHERE CodeType = 'ECCheck' AND CodeCat = 'ECHandShake' AND Description = 'Auto Posting for EC' LIMIT 1")
    String getAutoPostingGroupFormat();
}
