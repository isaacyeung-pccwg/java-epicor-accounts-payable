package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightPcReceipts {

	private Integer id;
	private Integer costItemId;
	private Date receiveDate;
	private BigDecimal receiveQty;
	private Date dateFrom;
	private Date dateTo;
	private Integer confirmFlag;
	private BigDecimal matchedQty;
	private String itemCode;
	private BigDecimal unitCost;

}
