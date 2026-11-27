package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class GenerateIsRequest {

	private Integer chargeToCompany;
	private String vendor;
	private String invoiceNumber;
	private Date invoiceReceiveDate;
	private Date invoiceDate;
	private Date paymentDueDate;
	private String currency;
	private BigDecimal invoiceAmount;
	private String creator;
	private String cnVerifier;
	private String functionalVerifier;
	private String paymentProcessor;
	private String voucherProcessor;
	private String paymentType;
	private String payTo;
	private String nettingFlag;
	private BigDecimal totalTaxAmount;
	private List<GenerateIsRequestItem> lineItems;

}
