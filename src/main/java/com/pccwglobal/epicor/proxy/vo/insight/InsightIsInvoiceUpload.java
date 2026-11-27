package com.pccwglobal.epicor.proxy.vo.insight;

import java.util.Date;

import lombok.Data;

@Data
public class InsightIsInvoiceUpload {

	private Integer id;
	private String identifier;
	private Date recordDate;
	private Date processDate;
	private String processState;
	private String processRemark;
	private String chargeToCompany;
	private String vendor;
	private String payTo;
	private String paymentType;
	private String invoiceNumber;
	private String invoiceReceiveDate;
	private String invoiceDate;
	private String paymentDueDate;
	private String currency;
	private String invoiceAmount;
	private String totalTaxAmount;
	private String ItemDescription;
	private String periodFrom;
	private String periodTo;
	private String quantity;
	private String vendorReference;
	private String poNumber;
	private String chargedAmount;
	private String disputeAmount;
	private String transactionCost;
	private String taxCode;
	private String taxRate;
	private String calculatedTaxAmount;
	private Integer newInvoiceId;

}
