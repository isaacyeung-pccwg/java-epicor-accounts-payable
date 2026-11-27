package com.pccwglobal.epicor.proxy.vo.epicor;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorAPInvoiceExpTGLC {

	@JsonProperty("Company")
	private String company;

	@JsonProperty("VendorNum")
	private Integer vendorNum;

	@JsonProperty("InvoiceNum")
	private String invoiceNum;

	@JsonProperty("InvoiceLine")
	private Integer invoiceLine;

	@JsonProperty("GroupID")
	private String groupID;

	@JsonProperty("RelatedToFile")
	private String relatedToFile;

	@JsonProperty("GLAccount")
	private String gLAccount;

	@JsonProperty("TGLCTranNum")
	private Integer tGLCTranNum;

	@JsonProperty("InvExpSeq")
	private Integer invExpSeq;

	@JsonProperty("SysRowID")
	private String sysRowID;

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

	@JsonProperty("GLAcctContext")
	private String gLAcctContext;

	@JsonProperty("BookID")
	private String bookID;

	@JsonProperty("COACode")
	private String cOACode;

	@JsonProperty("UserCanModify")
	private Boolean userCanModify;

	@JsonProperty("SegValue1")
	private String segValue1;

	@JsonProperty("SegValue2")
	private String segValue2;

	@JsonProperty("SegValue3")
	private String segValue3;

	@JsonProperty("SegValue4")
	private String segValue4;

	@JsonProperty("SegValue5")
	private String segValue5;

	@JsonProperty("SegValue6")
	private String segValue6;

	@JsonProperty("SegValue7")
	private String segValue7;

	@JsonProperty("SegValue8")
	private String segValue8;

	@JsonProperty("SegValue9")
	private String segValue9;

	@JsonProperty("SegValue10")
	private String segValue10;

	@JsonProperty("SegValue11")
	private String segValue11;

	@JsonProperty("SegValue12")
	private String segValue12;

	@JsonProperty("SegValue13")
	private String segValue13;

	@JsonProperty("SegValue14")
	private String segValue14;

	@JsonProperty("SegValue15")
	private String segValue15;

	@JsonProperty("SegValue16")
	private String segValue16;

	@JsonProperty("SegValue17")
	private String segValue17;

	@JsonProperty("SegValue18")
	private String segValue18;

	@JsonProperty("SegValue19")
	private String segValue19;

	@JsonProperty("SegValue20")
	private String segValue20;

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
	private Integer JournalLine;

	@JsonProperty("TranDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date tranDate;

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
	private Integer transAmt;

	@JsonProperty("SeqNum")
	private Integer seqNum;

	@JsonProperty("APInvoiceNum")
	private String aPInvoiceNum;

	@JsonProperty("CreateDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date createDate;

	@JsonProperty("FiscalYearSuffix")
	private String fiscalYearSuffix;

	@JsonProperty("FiscalCalendarID")
	private String fiscalCalendarID;

	@JsonProperty("CreditAmount")
	private Integer creditAmount;

	@JsonProperty("DebitAmount")
	private Integer debitAmount;

	@JsonProperty("BookCreditAmount")
	private Integer bookCreditAmount;

	@JsonProperty("BookDebitAmount")
	private Integer bookDebitAmount;

	@JsonProperty("CurrencyCode")
	private String currencyCode;

	@JsonProperty("RecordType")
	private String recordType;

	@JsonProperty("CorrAccUID")
	private Integer corrAccUID;

	@JsonProperty("ABTUID")
	private String aBTUID;

	@JsonProperty("RuleUID")
	private Integer ruleUID;

	@JsonProperty("Statistical")
	private Integer statistical;

	@JsonProperty("StatUOMCode")
	private String statUOMCode;

	@JsonProperty("DebitStatAmt")
	private Integer debitStatAmt;

	@JsonProperty("CreditStatAmt")
	private Integer creditStatAmt;

	@JsonProperty("IsModifiedByUser")
	private Boolean isModifiedByUser;

	@JsonProperty("SysRevID")
	private Integer sysRevID;

	@JsonProperty("MovementNum")
	private Integer movementNum;

	@JsonProperty("MovementType")
	private String movementType;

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
