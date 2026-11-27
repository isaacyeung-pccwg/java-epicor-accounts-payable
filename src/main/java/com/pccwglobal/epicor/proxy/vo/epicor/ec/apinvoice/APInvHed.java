package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvHed {
    @JsonProperty("Company")
    private String company;
    @JsonProperty("OpenPayable")
    private Boolean openPayable;
    @JsonProperty("VendorNum")
    private Integer vendorNum;
    @JsonProperty("InvoiceNum")
    private String invoiceNum;
    @JsonProperty("DebitMemo")
    private Boolean debitMemo;
    @JsonProperty("InvoiceDate")
    private String invoiceDate;
    @JsonProperty("TaxAmt")
    private Double taxAmt;
    @JsonProperty("DueDate")
    private String dueDate;
    @JsonProperty("GroupID")
    private String groupID;
    @JsonProperty("Posted")
    private Boolean posted;
    @JsonProperty("FiscalYear")
    private Integer fiscalYear;
    @JsonProperty("FiscalPeriod")
    private Integer fiscalPeriod;
    @JsonProperty("InvoiceRef")
    private String invoiceRef;
    @JsonProperty("InvoiceAmt")
    private Double invoiceAmt;
    @JsonProperty("DocInvoiceAmt")
    private Double docInvoiceAmt;
    @JsonProperty("InvoiceHeld")
    private Boolean invoiceHeld;
    @JsonProperty("PayHold")
    private Boolean payHold;
    @JsonProperty("Description")
    private String description;
    @JsonProperty("CurrencyCode")
    private String currencyCode;
    @JsonProperty("LegalNumber")
    private String legalNumber;
    @JsonProperty("CPay")
    private Boolean cPay;
    @JsonProperty("CPayInvoiceBal")
    private Double cPayInvoiceBal;
    @JsonProperty("CPayDocInvoiceBal")
    private Double cPayDocInvoiceBal;
    @JsonProperty("ApplyDate")
    private String applyDate;
    @JsonProperty("FiscalYearSuffix")
    private String fiscalYearSuffix;
    @JsonProperty("FiscalCalendarID")
    private String fiscalCalendarID;
    @JsonProperty("CorrectionInv")
    private Boolean correctionInv;
    @JsonProperty("PrePayment")
    private Boolean prePayment;
    @JsonProperty("APLOCID")
    private String aplocid;
    @JsonProperty("TranDocTypeID")
    private String tranDocTypeID;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("TWDeclareYear")
    private Integer tWDeclareYear;
    @JsonProperty("TWDeclarePeriod")
    private Integer tWDeclarePeriod;
    @JsonProperty("InvoiceType")
    private String invoiceType;
    @JsonProperty("PLInvoiceReference")
    private String pLInvoiceReference;
    @JsonProperty("ScrInvoiceVendorAmt")
    private Double scrInvoiceVendorAmt;
    @JsonProperty("ScrDocInvoiceVendorAmt")
    private Double scrDocInvoiceVendorAmt;
    @JsonProperty("ScrInvoiceAmt")
    private Double scrInvoiceAmt;
    @JsonProperty("ScrDocInvoiceAmt")
    private Double scrDocInvoiceAmt;
    @JsonProperty("ScrInvoiceBal")
    private Double scrInvoiceBal;
    @JsonProperty("ScrDocInvoiceBal")
    private Double scrDocInvoiceBal;
    @JsonProperty("ScrUnpostedBal")
    private Double scrUnpostedBal;
    @JsonProperty("ScrDocUnpostedBal")
    private Double scrDocUnpostedBal;
    @JsonProperty("InvoiceVariance")
    private Double invoiceVariance;
    @JsonProperty("DocInvoiceVariance")
    private Double docInvoiceVariance;
    @JsonProperty("CPayOpenPayable")
    private Boolean cPayOpenPayable;
    @JsonProperty("VendorNumName")
    private String vendorNumName;
    @JsonProperty("VendorNumVendorID")
    private String vendorNumVendorID;
    @JsonProperty("TranDocTypeDescription")
    private String tranDocTypeDescription;
    @JsonProperty("Rpt1ScrInvoiceAmt")
    private Double rpt1ScrInvoiceAmt;
    @JsonProperty("Rpt2ScrInvoiceAmt")
    private Double rpt2ScrInvoiceAmt;
    @JsonProperty("Rpt3ScrInvoiceAmt")
    private Double rpt3ScrInvoiceAmt;
    @JsonProperty("Rpt1InvoiceVariance")
    private Double rpt1InvoiceVariance;
    @JsonProperty("Rpt2InvoiceVariance")
    private Double rpt2InvoiceVariance;
    @JsonProperty("Rpt3InvoiceVariance")
    private Double rpt3InvoiceVariance;
    @JsonProperty("Rpt1ScrInvoiceVendorAmt")
    private Double rpt1ScrInvoiceVendorAmt;
    @JsonProperty("Rpt2ScrInvoiceVendorAmt")
    private Double rpt2ScrInvoiceVendorAmt;
    @JsonProperty("Rpt3ScrInvoiceVendorAmt")
    private Double rpt3ScrInvoiceVendorAmt;
    @JsonProperty("RowMod")
    private String rowMod;
}
