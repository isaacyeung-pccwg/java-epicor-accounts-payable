package com.pccwglobal.epicor.proxy.converter;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.EpicorECAPInvoice;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.EpicorECAPInvoiceDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherHeader;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface EcVoucherConverter {

    @Mappings({
            @Mapping(target="company", source="header.company"),
            @Mapping(target="vendorNum", source="vendorNum"),
            @Mapping(target="invoiceNum", source="header.ecRefNo"),
            @Mapping(target="invoiceDate", source="header.invoiceDate"),
            @Mapping(target="dueDate", source="header.dueDate"),
            @Mapping(target="description", source="header.description"),
            @Mapping(target="currencyCode", source="header.currencyCode"),
            @Mapping(target="applyDate", source="header.applyDate"),
            @Mapping(target="scrDocInvoiceVendorAmt", source="header.totalAmt"),
            @Mapping(target="payMethodName", source="header.paymentCode"),
            @Mapping(target="groupID", source="groupId")
    })
    EpicorECAPInvoice insightEcVoucherHeaderToEpicorApInvoice(InsightECVoucherHeader header, Integer vendorNum, String groupId);

    @Mappings({
            @Mapping(target="company", source="header.company"),
            @Mapping(target="vendorNum", source="vendorNum"),
            @Mapping(target="invoiceNum", source="header.ecRefNo"),
            @Mapping(target="invoiceLine", source="detail.sequence"),
            @Mapping(target="description", source="detail.description"),
            @Mapping(target="docScrUnitCost", source="detail.unitPrice"),
            @Mapping(target="scrOurQty", source="detail.qtyOrdered"),
            @Mapping(target="scrVendorQty", source="detail.qtyOrdered")
    })
    EpicorECAPInvoiceDetail insightEcVoucherDetailToEpicorApInvoiceDetail(InsightECVoucherHeader header, InsightECVoucherDetail detail, Integer vendorNum);
}
