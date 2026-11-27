package com.pccwglobal.epicor.proxy.vo.epicor.ec.baml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FindEcApInvoiceResult {
    @JsonProperty("APInvHed_InvoiceNum")
    private String aPInvHedInvoiceNum;
    @JsonProperty("APInvHed_LegalNumber")
    private String aPInvHedLegalNumber;
    @JsonProperty("Vendor_Name")
    private String vendorName;
    @JsonProperty("APTran_DocTranAmt")
    private Double aPTranDocTranAmt;
    @JsonProperty("APTran_InvoiceDate")
    private String aPTranInvoiceDate;
    @JsonProperty("APTran_ChangeDate")
    private String aPTranChangeDate;
    @JsonProperty("CheckHed_CurrencyCode")
    private String checkHedCurrencyCode;
    @JsonProperty("Vendor_VendorID")
    private String vendor_VendorID;
}
