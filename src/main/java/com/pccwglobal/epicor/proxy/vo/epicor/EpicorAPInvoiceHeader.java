package com.pccwglobal.epicor.proxy.vo.epicor; 

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorAPInvoiceHeader {

	@JsonProperty("Company")
	private String company;

	@JsonProperty("VendorNum")
	private Integer vendorNum;

	@JsonProperty("InvoiceNum")
	private String invoiceNum;

	@JsonProperty("DebitMemo")
	private Boolean debitMemo;

	@JsonProperty("InvoiceDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date invoiceDate;

	@JsonProperty("TermsCode")
	private String termsCode;

	@JsonProperty("DueDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date dueDate;

	@JsonProperty("GroupID")
	private String groupID;

	@JsonProperty("Posted")
	private Boolean posted;

	@JsonProperty("EntryPerson")
	private String entryPerson;

	@JsonProperty("InvoiceComment")
	private String invoiceComment;

	@JsonProperty("Description")
	private String description;

	@JsonProperty("CurrencyCode")
	private String currencyCode;

	@JsonProperty("ExchangeRate")
	private BigDecimal exchangeRate;

	@JsonProperty("ApplyDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date applyDate;

	@JsonProperty("ChangedBy")
	private String changedBy;

	@JsonProperty("ChangeDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'hh:mm:ss")
	private Date changeDate;

	@JsonProperty("PayMethodName")
	private String payMethodName;

	@JsonProperty("LegalNumber")
	private String legalNumber;

	@JsonProperty("ScrInvoiceVendorAmt")
	private BigDecimal scrInvoiceVendorAmt;

	@JsonProperty("ScrDocInvoiceVendorAmt")
	private BigDecimal scrDocInvoiceVendorAmt;

	@JsonProperty("TranDocTypeID")
	private String tranDocTypeID;

	@JsonProperty("TaxRegionCode")
	private String taxRegionCode;

	@JsonProperty("ScrDocTotInvoiceAmt")
	private BigDecimal scrDocTotInvoiceAmt;

	@JsonProperty("TaxAmt")
	private BigDecimal taxAmt;

	@JsonProperty("RowMod")
	private String rowMod;

	@JsonProperty("ReadyToCalc")
	private Boolean readyToCalc;

	@JsonProperty("DocInvoiceVariance")
	private BigDecimal docInvoiceVariance;

	@JsonProperty("Rpt1InvoiceVariance")
	private BigDecimal rpt1InvoiceVariance;

	@JsonProperty("Rpt1ScrInvoiceVendorAmt")
	private BigDecimal rpt1ScrInvoiceVendorAmt;

	@JsonProperty("APInvDtls")
	private List<EpicorAPInvoiceDetail> aPInvDtls;

}
