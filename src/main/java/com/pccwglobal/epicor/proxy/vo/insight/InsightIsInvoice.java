package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class InsightIsInvoice {

	private boolean isInsert;
	private Integer id;
	private Integer signedCo;
	private String vendorCode;
	private String invoiceNum;
	private String normalizedInvoiceNum;
	private Date receiveDate;
	private Date invoiceDate;
	private Date dueDate;
	private String paymentTerm;
	private String currency;
	private BigDecimal invoiceAmount;
	private String invoiceStatus;
	private Integer invCurrentStep;
	private Integer nextPaymentSeq;
	private String createUser;
	private Date createDate;
	private String lastUpdUser;
	private Date lastUpdDate;
	private String paytoCode;
	private String paymentCode;
	private String chargeCompName;
	private String nettingFlag;

}
