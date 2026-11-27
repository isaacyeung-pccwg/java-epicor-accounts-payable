package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class GenerateIsRequestItem {

	private String vendorReference;
	private String poNumber;
	private Date periodFrom;
	private Date periodTo;
	private BigDecimal quantity;
	private String itemDescription;
	private BigDecimal chargedAmount;
	private BigDecimal disputeAmount;
	private Integer transactionCost;
	private String taxCode;
	private String requester;
	private String nettingFlag;
	private BigDecimal taxRate;
	private BigDecimal calculatedTaxAmount;
	private Integer invoiceUploadId;
	private List<GenerateIsMatchedItem> matchedItems;
	private List<InsightInterCoServOrderCreateIs> createIsList;

}
