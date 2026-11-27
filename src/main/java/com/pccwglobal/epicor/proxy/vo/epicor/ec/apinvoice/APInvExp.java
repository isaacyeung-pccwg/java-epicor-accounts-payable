package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvExp {
    @JsonProperty("Company")
    private String company;
    @JsonProperty("VendorNum")
    private Integer vendorNum;
    @JsonProperty("InvoiceNum")
    private String invoiceNum;
    @JsonProperty("InvoiceLine")
    private Integer invoiceLine;
    @JsonProperty("InvExpSeq")
    private Integer invExpSeq;
    @JsonProperty("ExpAmt")
    private Double expAmt;
    @JsonProperty("RefType")
    private String refType;
    @JsonProperty("RefCode")
    private String refCode;
    @JsonProperty("RefCodeDesc")
    private String refCodeDesc;
    @JsonProperty("GlbCompany")
    private String glbCompany;
    @JsonProperty("GlbVendorNum")
    private Integer glbVendorNum;
    @JsonProperty("GlbInvoiceNum")
    private String glbInvoiceNum;
    @JsonProperty("GlbInvoiceLine")
    private Integer glbInvoiceLine;
    @JsonProperty("GlbInvExpSeq")
    private Integer glbInvExpSeq;
    @JsonProperty("ExtCompanyID")
    private String extCompanyID;
    @JsonProperty("ExtRefType")
    private String extRefType;
    @JsonProperty("ExtRefCode")
    private String extRefCode;
    @JsonProperty("MultiCompany")
    private Boolean multiCompany;
    @JsonProperty("Rpt1ExpAmt")
    private Double rpt1ExpAmt;
    @JsonProperty("Rpt2ExpAmt")
    private Double rpt2ExpAmt;
    @JsonProperty("Rpt3ExpAmt")
    private Double rpt3ExpAmt;
    @JsonProperty("DocExpAmt")
    private Double docExpAmt;
    @JsonProperty("SysRevID")
    private Integer sysRevID;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("NonDedTax")
    private Boolean nonDedTax;
    @JsonProperty("NonDedTaxRelatedToSchema")
    private String nonDedTaxRelatedToSchema;
    @JsonProperty("NonDedTaxRelatedToTable")
    private String nonDedTaxRelatedToTable;
    @JsonProperty("NonDedTaxRelatedToSysRowID")
    private String nonDedTaxRelatedToSysRowID;
    @JsonProperty("AllowUpdate")
    private Boolean allowUpdate;
    @JsonProperty("BookID")
    private String bookID;
    @JsonProperty("COACode")
    private String cOACode;
    @JsonProperty("CurrencyCode")
    private String currencyCode;
    @JsonProperty("CurrencySwitch")
    private Boolean currencySwitch;
    @JsonProperty("DebitMemo")
    private Boolean debitMemo;
    @JsonProperty("DocScrExpAmt")
    private Double docScrExpAmt;
    @JsonProperty("EnableExtRefCode")
    private Boolean enableExtRefCode;
    @JsonProperty("EnableMultiCompany")
    private Boolean enableMultiCompany;
    @JsonProperty("EnableRefCode")
    private Boolean enableRefCode;
    @JsonProperty("ExpDispGLAcct")
    private String expDispGLAcct;
    @JsonProperty("ExpGlbDispGLAcct")
    private String expGlbDispGLAcct;
    @JsonProperty("ExtCOACode")
    private String extCOACode;
    @JsonProperty("ExtGLAccount")
    private String extGLAccount;
    @JsonProperty("ExtGLAccountDesc")
    private String extGLAccountDesc;
    @JsonProperty("ExtRefAcctChart")
    private String extRefAcctChart;
    @JsonProperty("ExtRefAcctDept")
    private String extRefAcctDept;
    @JsonProperty("ExtRefAcctDiv")
    private String extRefAcctDiv;
    @JsonProperty("ExtRefCodeList")
    private String extRefCodeList;
    @JsonProperty("ExtRefCodeStatus")
    private String extRefCodeStatus;
    @JsonProperty("ExtRefDisplayAccount")
    private String extRefDisplayAccount;
    @JsonProperty("GLAccount")
    private String gLAccount;
    @JsonProperty("GLAccountDesc")
    private String gLAccountDesc;
    @JsonProperty("GroupID")
    private String groupID;
    @JsonProperty("Posted")
    private Boolean posted;
    @JsonProperty("RefCodeList")
    private String refCodeList;
    @JsonProperty("RefCodeStatus")
    private String refCodeStatus;
    @JsonProperty("Rpt1ScrExpAmt")
    private Double rpt1ScrExpAmt;
    @JsonProperty("Rpt2ScrExpAmt")
    private Double rpt2ScrExpAmt;
    @JsonProperty("Rpt3ScrExpAmt")
    private Double rpt3ScrExpAmt;
    @JsonProperty("ScrExpAmt")
    private Double scrExpAmt;
    @JsonProperty("BitFlag")
    private Integer bitFlag;
    @JsonProperty("ExtRefCodeRefCodeDesc")
    private String extRefCodeRefCodeDesc;
    @JsonProperty("InvoiceNumDescription")
    private String invoiceNumDescription;
    @JsonProperty("VendorNumAddress3")
    private String vendorNumAddress3;
    @JsonProperty("VendorNumTermsCode")
    private String vendorNumTermsCode;
    @JsonProperty("VendorNumAddress1")
    private String vendorNumAddress1;
    @JsonProperty("VendorNumState")
    private String vendorNumState;
    @JsonProperty("VendorNumVendorID")
    private String vendorNumVendorID;
    @JsonProperty("VendorNumAddress2")
    private String vendorNumAddress2;
    @JsonProperty("VendorNumCurrencyCode")
    private String vendorNumCurrencyCode;
    @JsonProperty("VendorNumName")
    private String vendorNumName;
    @JsonProperty("VendorNumCountry")
    private String vendorNumCountry;
    @JsonProperty("VendorNumDefaultFOB")
    private String vendorNumDefaultFOB;
    @JsonProperty("VendorNumCity")
    private String vendorNumCity;
    @JsonProperty("VendorNumZIP")
    private String vendorNumZIP;
    @JsonProperty("RowMod")
    private String rowMod;
}
