package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoHeader {
    @JsonProperty("PONum")
    private Integer poNum;
    @JsonProperty("OrderDate")
    private String orderDate;
    @JsonProperty("POType")
    private String poType;
    @JsonProperty("VendorVendorID")
    private String vendorVendorID;
    @JsonProperty("VendorName")
    private String vendorName;
    @JsonProperty("VendorCity")
    private String vendorCity;
    @JsonProperty("VendorCountry")
    private String vendorCountry;
    @JsonProperty("VendorAddress1")
    private String vendorAddress1;
    @JsonProperty("VendorAddress2")
    private String vendorAddress2;
    @JsonProperty("VendorAddress3")
    private String vendorAddress3;
    @JsonProperty("VendorCntPhoneNum")
    private String vendorCntPhoneNum;
    @JsonProperty("TotalTax")
    private BigDecimal totalTax;
    @JsonProperty("TotalCharges")
    private BigDecimal totalCharges;
    @JsonProperty("TotalMiscCharges")
    private BigDecimal totalMiscCharges;
    @JsonProperty("TotalOrder")
    private BigDecimal totalOrder;
    @JsonProperty("BuyerIDName")
    private String buyerIDName;
    @JsonProperty("VendorNum")
    private Integer vendorNum;
    @JsonProperty("ApprovalStatus")
    private String approvalStatus;
    @JsonProperty("Approve")
    private Boolean readyToApprove;
    @JsonProperty("ApprovedBy")
    private String approvedBy;
    @JsonProperty("ApprovedDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date approvedDate;
    @JsonProperty("CurrencyCode")
    private String currencyCode;
    @JsonProperty("VoidOrder")
    private Boolean voidOrder;
    @JsonProperty("ReadyToPrint")
    private Boolean readyToPrint = true;
}
