package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvHedTransfer {
    @JsonProperty("ApplyDate")
    private String applyDate;
    @JsonProperty("Company")
    private String company;
    @JsonProperty("CurrencyCode")
    private String currencyCode;
    @JsonProperty("DocInvoiceAmt")
    private Double docInvoiceAmt;
    @JsonProperty("EntryPerson")
    private String entryPerson;
    @JsonProperty("GroupID")
    private String groupID;
    @JsonProperty("InvoiceAmt")
    private Double invoiceAmt;
    @JsonProperty("InvoiceDate")
    private String invoiceDate;
    @JsonProperty("InvoiceHeld")
    private Boolean invoiceHeld;
    @JsonProperty("InvoiceNum")
    private String invoiceNum;
    @JsonProperty("LegalNumber")
    private String legalNumber;
    @JsonProperty("VendorNum")
    private Integer vendorNum;
    @JsonProperty("VendorNumName")
    private String vendorNumName;
    @JsonProperty("VendorNumVendorID")
    private String vendorNumVendorID;
    @JsonProperty("SelectedForAction")
    private Boolean selectedForAction;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("RowMod")
    private String rowMod;
}
