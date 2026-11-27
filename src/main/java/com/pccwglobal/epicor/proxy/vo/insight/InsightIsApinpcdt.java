package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class InsightIsApinpcdt {

	private Integer id;
	private Integer isid;
	private String identifier;
	private String lastUpdUser;
	private String processed;
	private String wONum;
	private String lineComment;
	private Integer matchCostItemID;
	private Integer capexFlag;
	private String trxCtrlNum;
	private Integer trxType;
	private Integer sequenceId;
	private String locationCode;
	private String itemCode;
	private Integer bulkFlag;
	private BigDecimal qtyOrdered;
	private BigDecimal qtyReceived;
	private BigDecimal qtyReturned;
	private BigDecimal qtyPrevReturned;
	private String approvalCode;
	private String taxCode;
	private String returnCode;
	private String code1099;
	private String poCtrlNum;
	private String unitCode;
	private BigDecimal unitPrice;
	private BigDecimal amtDiscount;
	private BigDecimal amtFreight;
	private BigDecimal amtTax;
	private BigDecimal amtMisc;
	private BigDecimal amtExtended;
	private BigDecimal calcTax;
	private Date dateEntered;
	private String glExpAcct;
	private String newGlExpAcct;
	private String rmaNum;
	private String lineDesc;
	private Integer serialId;
	private Integer companyId;
	private Boolean poOrigFlag;
	private String recCompanyCode;
	private String newRecCompanyCode;
	private String referenceCode;
	private String newReferenceCode;
	private String orgId;
	private BigDecimal amtNonrecoverableTax;
	private BigDecimal amtTaxDet;

}
