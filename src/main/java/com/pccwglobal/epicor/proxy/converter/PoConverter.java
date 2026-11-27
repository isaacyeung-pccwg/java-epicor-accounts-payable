package com.pccwglobal.epicor.proxy.converter;

import com.pccwglobal.epicor.proxy.vo.epicor.po.PoHeader;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPoHeader;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface PoConverter {

    @Mappings({
            @Mapping(target="orderDate", source="orderDate"),
            @Mapping(target="poNum", source="poNum"),
            @Mapping(target="type", source="poType"),
            @Mapping(target="vendor.name", source="vendorName"),
            @Mapping(target="vendor.city", source="vendorCity"),
            @Mapping(target="vendor.country", source="vendorCountry"),
            @Mapping(target="vendor.address1", source="vendorAddress1"),
            @Mapping(target="vendor.address2", source="vendorAddress2"),
            @Mapping(target="vendor.address3", source="vendorAddress3"),
            @Mapping(target="vendor.phone", source="vendorCntPhoneNum"),
            @Mapping(target="vendor.id", source="vendorVendorID"),
            @Mapping(target="totalTax", source="totalTax"),
            @Mapping(target="totalCharges", source="totalCharges"),
            @Mapping(target="totalMiscCharges", source="totalMiscCharges"),
            @Mapping(target="totalOrder", source="totalOrder"),
            @Mapping(target="buyerName", source="buyerIDName"),
    })
    InsightPoHeader epicorPoHeaderToInsightPoHeader(PoHeader poHeader);



}
