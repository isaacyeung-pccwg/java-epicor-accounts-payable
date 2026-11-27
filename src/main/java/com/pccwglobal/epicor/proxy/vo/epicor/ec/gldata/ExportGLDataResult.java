package com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata;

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
public class ExportGLDataResult {

    @JsonProperty("GLJrnDtl_BookCreditAmount")
    private BigDecimal gLJrnDtlBookCreditAmount;
    @JsonProperty("GLJrnDtl_BookDebitAmount")
    private BigDecimal gLJrnDtlBookDebitAmount;
    @JsonProperty("GLJrnDtl_Company")
    private String gLJrnDtlCompany;
    @JsonProperty("Currency_CurrencyID")
    private String currencyCurrencyID;
    @JsonProperty("GLJrnDtl_CreditAmount")
    private BigDecimal gLJrnDtlCreditAmount;
    @JsonProperty("GLJrnDtl_CurrencyCode")
    private String gLJrnDtlCurrencyCode;
    @JsonProperty("GLJrnDtl_DebitAmount")
    private BigDecimal gLJrnDtlDebitAmount;
    @JsonProperty("GLJrnDtl_Description")
    private String gLJrnDtlDescription;
    @JsonProperty("GLJrnDtl_FiscalPeriod")
    private Integer gLJrnDtlFiscalPeriod;
    @JsonProperty("GLJrnDtl_FiscalYear")
    private Integer gLJrnDtlFiscalYear;
    @JsonProperty("GLJrnDtl_GLAccount")
    private String gLJrnDtlGLAccount;
    @JsonProperty("GLJrnDtl_LegalNumber")
    private String gLJrnDtlLegalNumber;
    @JsonProperty("GLJrnDtl_JournalCode")
    private String gLJrnDtlJournalCode;
    @JsonProperty("GLJrnDtl_JournalNum")
    private Integer gLJrnDtlJournalNum;
    @JsonProperty("GLJrnDtl_JournalLine")
    private Integer gLJrnDtlJournalLine;
    @JsonProperty("GLJrnDtl_JEDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date gLJrnDtlJEDate;
    @JsonProperty("GLJrnDtl_Posted")
    private Boolean gLJrnDtlPosted;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonProperty("GLJrnDtl_PostedDate")
    private Date gLJrnDtlPostedDate;
    @JsonProperty("GLJrnDtl_SegValue1")
    private String gLJrnDtlSegValue1;
    @JsonProperty("GLJrnDtl_SegValue2")
    private String gLJrnDtlSegValue2;
    @JsonProperty("GLJrnDtl_SegValue3")
    private String gLJrnDtlSegValue3;
    @JsonProperty("GLJrnDtl_SourceModule")
    private String gLJrnDtlSourceModule;
    @JsonProperty("CheckHed_CheckAmt")
    private BigDecimal checkHedCheckAmt;
    @JsonProperty("Vendor_VendorID")
    private String vendorVendorID;
    @JsonProperty("APTran_DocTranAmt")
    private BigDecimal aPTranDocTranAmt;
    @JsonProperty("Vendor_APTran_VendorID")
    private String vendorAPTranVendorID;
    @JsonProperty("APInvHed_DocInvoiceAmt")
    private BigDecimal aPInvHedDocInvoiceAmt;
    @JsonProperty("Vendor_APInvHed_VendorID")
    private String vendorAPInvHedVendorID;
    @JsonProperty("APInvDtl_PartNum")
    private String aPInvDtlPartNum;
    @JsonProperty("Vendor_APInvExp_VendorID")
    private String vendorAPInvExpVendorID;
    @JsonProperty("Customer_CustID")
    private String customerCustID;
    @JsonProperty("Customer_CashDtl_CustID")
    private String customerCashDtlCustID;
    @JsonProperty("Customer_InvcHead_CustID")
    private String customerInvcHeadCustID;
    @JsonProperty("Customer_InvcDtl_CustID")
    private String customerInvcDtlCustID;
    @JsonProperty("InvcDtl_XPartNum")
    private String invcDtlXPartNum;
    @JsonProperty("APInvDtl_TaxCatID")
    private String apInvDtlTaxCatID;
//    
//    @JsonProperty("GLJrnDtl_BookCreditAmount")
//    private BigDecimal gLJrnDtlBookCreditAmount;
//    @JsonProperty("GLJrnDtl_BookDebitAmount")
//    private BigDecimal gLJrnDtlBookDebitAmount;
//    @JsonProperty("GLJrnDtl_Company")
//    private String gLJrnDtlCompany;
//    @JsonProperty("GLJrnDtl_CreditAmount")
//    private BigDecimal gLJrnDtlCreditAmount;
//    @JsonProperty("GLJrnDtl_CurrencyCode")
//    private String gLJrnDtlCurrencyCode;
//    @JsonProperty("GLJrnDtl_DebitAmount")
//    private BigDecimal gLJrnDtlDebitAmount;
//    @JsonProperty("GLJrnDtl_Description")
//    private String gLJrnDtlDescription;
//    @JsonProperty("GLJrnDtl_FiscalPeriod")
//    private Integer gLJrnDtlFiscalPeriod;
//    @JsonProperty("GLJrnDtl_FiscalYear")
//    private Integer gLJrnDtlFiscalYear;
//    @JsonProperty("GLJrnDtl_GLAccount")
//    private String gLJrnDtlGLAccount;
//    @JsonProperty("GLJrnDtl_LegalNumber")
//    private String gLJrnDtlLegalNumber;
//    @JsonProperty("GLJrnDtl_JournalCode")
//    private String gLJrnDtlJournalCode;
//    @JsonProperty("GLJrnDtl_JournalLine")
//    private Integer gLJrnDtlJournalLine;
//    @JsonProperty("GLJrnDtl_JournalNum")
//    private Integer gLJrnDtlJournalNum;
//    @JsonProperty("GLJrnDtl_APInvoiceNum")
//    private String gLJrnDtlAPInvoiceNum;
//    @JsonProperty("GLJrnDtl_ARInvoiceNum")
//    private Integer gLJrnDtlARInvoiceNum;
//    @JsonProperty("GLJrnDtl_CheckNum")
//    private Integer gLJrnDtlCheckNum;
//    @JsonProperty("GLJrnDtl_CRHeadNum")
//    private Integer gLJrnDtlCRHeadNum;
//    @JsonProperty("GLJrnDtl_CustNum")
//    private Integer gLJrnDtlCustNum;
//    @JsonProperty("GLJrnDtl_JEDate")
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private Date gLJrnDtlJEDate;
//    @JsonProperty("GLJrnDtl_Posted")
//    private Boolean gLJrnDtlPosted;
//    @JsonProperty("GLJrnDtl_PostedDate")
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
//    private Date gLJrnDtlPostedDate;
//    @JsonProperty("GLJrnDtl_SegValue1")
//    private String gLJrnDtlSegValue1;
//    @JsonProperty("GLJrnDtl_SegValue2")
//    private String gLJrnDtlSegValue2;
//    @JsonProperty("GLJrnDtl_SegValue3")
//    private String gLJrnDtlSegValue3;
//    @JsonProperty("GLJrnDtl_SegValue4")
//    private String gLJrnDtlSegValue4;
//    @JsonProperty("GLJrnDtl_SegValue5")
//    private String gLJrnDtlSegValue5;
//    @JsonProperty("GLJrnDtl_SegValue6")
//    private String gLJrnDtlSegValue6;
//    @JsonProperty("APInvHed_CurrencyCode")
//    private String aPInvHedCurrencyCode;
//    @JsonProperty("APInvHed_DocInvoiceAmt")
//    private BigDecimal aPInvHedDocInvoiceAmt;
//    @JsonProperty("Vendor_VendorID")
//    private String vendorVendorID;
//    @JsonProperty("Vendor_Name")
//    private String vendorName;
//    @JsonProperty("CheckHed_DocPaymentTotal")
//    private BigDecimal checkHedDocPaymentTotal;
//    @JsonProperty("CheckHed_CurrencyCode")
//    private String checkHedCurrencyCode;
//    @JsonProperty("Vendor1_VendorID")
//    private String vendor1VendorID;
//    @JsonProperty("Vendor1_Name")
//    private String vendor1Name;
//    @JsonProperty("InvcHead_CurrencyCode")
//    private String invcHeadCurrencyCode;
//    @JsonProperty("InvcHead_DocInvoiceAmt")
//    private BigDecimal invcHeadDocInvoiceAmt;
//    @JsonProperty("Customer_CustID")
//    private String customerCustID;
//    @JsonProperty("Customer_Name")
//    private String customerName;
//    @JsonProperty("CashHead_CurrencyCode")
//    private String cashHeadCurrencyCode;
//    @JsonProperty("CashHead_DocTranAmt")
//    private BigDecimal cashHeadDocTranAmt;
//    @JsonProperty("Customer1_Name")
//    private String customer1Name;
//    @JsonProperty("Customer1_CustID")
//    private String customer1CustID;
//    @JsonProperty("InvcDtl1_LineDesc")
//    private String invcDtl1LineDesc;
//    @JsonProperty("InvcDtl1_XPartNum")
//    private String invcDtl1XPartNum;
//    @JsonProperty("InvcDtl1_DocUnitPrice")
//    private BigDecimal invcDtl1DocUnitPrice;
//    @JsonProperty("APInvDtl_DocUnitCost")
//    private BigDecimal aPInvDtlDocUnitCost;
//    @JsonProperty("APInvDtl_LineComment")
//    private String aPInvDtlLineComment;
//    @JsonProperty("APInvDtl_VenPartNum")
//    private String aPInvDtlVenPartNum;
//    @JsonProperty("APInvDtl_TaxCatID")
//    private String aPInvDtlTaxCatID;
//    @JsonProperty("GLJrnDtl_SourceModule")
//    private String gLJrnDtlSourceModule;
}
