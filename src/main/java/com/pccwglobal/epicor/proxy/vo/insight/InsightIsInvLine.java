package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class InsightIsInvLine {

	private boolean isInsert;
	private Integer id;
	private Integer invoiceId;
	private Integer invoiceLine;
	private String description;
	private Date periodFrom;
	private Date periodTo;
	private BigDecimal chargeQty;
	private String vendorRef;
	private String poNum;
	private BigDecimal invAmount;
	private BigDecimal disputeAmount;
	private String lineStatus;
	private Integer currentStep;
	private String prRequester;
	private Integer prLineId;
	private String nettingFlag;
	private Integer taxFlag;
	private String recordType;
	private String glCode;
	private String createUser;
	private Date createDate;
	private String lastUpdUser;
	private Date lastUpdDate;
	private String taxCode;
	private BigDecimal taxAmount;
	private List<GenerateIsMatchedItem> matchedItems;

}
