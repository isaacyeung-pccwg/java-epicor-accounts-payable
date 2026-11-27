package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class GenerateIsMatchedItem {

	private Integer receiptId;
	private BigDecimal matchQty;
	private InsightPcCostItem costItem;
	private Integer originalInvoiceId;
	private Integer originalInvLineId;

}
