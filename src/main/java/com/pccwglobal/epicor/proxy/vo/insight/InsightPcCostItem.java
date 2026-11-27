package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class InsightPcCostItem {

	private Integer id;
	private Integer signedCo;
	private String vendorCode;
	private String srNum;
	private String costType;
	private String costCat;
	private String costSubCat;
	private String poNum;
	private String itemCode;
	private String currency;
	private BigDecimal unitCost;
//	private BigDecimal usdAmount;
	private String glCode;
	private String ccc;
	private String wONum;
	private String vendorDocNum;
	private String vendorCircuitID;
	private String itemStatus;
	private String pccwgServiceID;
	private String budgetType;
	private String shipToLoc;

}
