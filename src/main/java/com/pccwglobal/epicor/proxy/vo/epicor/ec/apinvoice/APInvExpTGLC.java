package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvExpTGLC {
    @JsonProperty("Company")
    private String company;
    @JsonProperty("RelatedToFile")
    private String relatedToFile;
    @JsonProperty("Key1")
    private String key1;
    @JsonProperty("Key2")
    private String key2;
    @JsonProperty("Key3")
    private String key3;
    @JsonProperty("Key4")
    private String key4;
    @JsonProperty("Key5")
    private String key5;
    @JsonProperty("Key6")
    private String key6;
    @JsonProperty("TGLCTranNum")
    private Integer tGLCTranNum;
    @JsonProperty("GLAcctContext")
    private String gLAcctContext;
    @JsonProperty("BookID")
    private String bookID;
    @JsonProperty("COACode")
    private String cOACode;
    @JsonProperty("GLAccount")
    private String gLAccount;
    @JsonProperty("UserCanModify")
    private Boolean userCanModify;
    @JsonProperty("SysGLControlType")
    private String sysGLControlType;
    @JsonProperty("SysGLControlCode")
    private String sysGLControlCode;
    @JsonProperty("ExtCompanyID")
    private String extCompanyID;
    @JsonProperty("IsExternalCompany")
    private Boolean isExternalCompany;
    @JsonProperty("FiscalYear")
    private Integer fiscalYear;
    @JsonProperty("JournalCode")
    private String journalCode;
    @JsonProperty("JournalNum")
    private Integer journalNum;
    @JsonProperty("JournalLine")
    private Integer journalLine;
    @JsonProperty("TranSource")
    private String tranSource;
    @JsonProperty("LaborHedSeq")
    private Integer laborHedSeq;
    @JsonProperty("LaborDtlSeq")
    private Integer laborDtlSeq;
    @JsonProperty("SysTime")
    private Integer sysTime;
    @JsonProperty("TranNum")
    private Integer tranNum;
    @JsonProperty("ARInvoiceNum")
    private Integer aRInvoiceNum;
    @JsonProperty("TransAmt")
    private Double transAmt;
    @JsonProperty("InvoiceLine")
    private Integer invoiceLine;
    @JsonProperty("SeqNum")
    private Integer seqNum;
    @JsonProperty("VendorNum")
    private Integer vendorNum;
    @JsonProperty("APInvoiceNum")
    private String aPInvoiceNum;
    @JsonProperty("FiscalYearSuffix")
    private String fiscalYearSuffix;
    @JsonProperty("FiscalCalendarID")
    private String fiscalCalendarID;
    @JsonProperty("CreditAmount")
    private Double creditAmount;
    @JsonProperty("DebitAmount")
    private Double debitAmount;
    @JsonProperty("BookCreditAmount")
    private Double bookCreditAmount;
    @JsonProperty("BookDebitAmount")
    private Double bookDebitAmount;
    @JsonProperty("CurrencyCode")
    private String currencyCode;
    @JsonProperty("RecordType")
    private String recordType;
    @JsonProperty("CorrAccUID")
    private Integer corrAccUID;
    @JsonProperty("ABTUID")
    private String abtuid;
    @JsonProperty("RuleUID")
    private Integer ruleUID;
    @JsonProperty("Statistical")
    private Integer statistical;
    @JsonProperty("StatUOMCode")
    private String statUOMCode;
    @JsonProperty("DebitStatAmt")
    private Double debitStatAmt;
    @JsonProperty("CreditStatAmt")
    private Double creditStatAmt;
    @JsonProperty("IsModifiedByUser")
    private Boolean isModifiedByUser;
    @JsonProperty("SysRevID")
    private Integer sysRevID;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("MovementNum")
    private Integer movementNum;
    @JsonProperty("MovementType")
    private String movementType;
    @JsonProperty("InvExpSeq")
    private Integer invExpSeq;
    @JsonProperty("InvoiceNum")
    private String invoiceNum;
    @JsonProperty("GroupID")
    private String groupID;
    @JsonProperty("BitFlag")
    private Integer bitFlag;
    @JsonProperty("COADescription")
    private String cOADescription;
    @JsonProperty("GLAccountGLShortAcct")
    private String gLAccountGLShortAcct;
    @JsonProperty("GLAccountAccountDesc")
    private String gLAccountAccountDesc;
    @JsonProperty("GLAccountGLAcctDisp")
    private String gLAccountGLAcctDisp;
    @JsonProperty("GLBookCurrencyCode")
    private String gLBookCurrencyCode;
    @JsonProperty("GLBookDescription")
    private String gLBookDescription;
    @JsonProperty("RowMod")
    private String rowMod;
}
