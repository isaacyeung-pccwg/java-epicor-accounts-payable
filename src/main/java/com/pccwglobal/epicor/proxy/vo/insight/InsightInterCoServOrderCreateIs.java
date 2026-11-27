package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightInterCoServOrderCreateIs {

	private Integer id;
	private String identifier;
	private Date recordDate;
	private Date processDate;
	private String processState;
	private String processRemark;
	private Integer interCoInvcCreditRptId;
	private String invcDtlPaidType;
	private BigDecimal invcDtlCharge;
	private String invcDtlTaxRate;
	private String invcDtlDescription;
	private Integer interCoServOrderId;
	private Integer interCoNetCoServOrderId;
	private String interCoServOrderType;
	private Integer reqId;
	private Integer costItemId;
	private Integer receiptId;
	private Integer newIsId;
	private BigDecimal receiveQty;
	private Date dateFrom;
	private Date dateTo;
	private BigDecimal unitCost;
	private String itemStatus;
	private Integer signedCo;
	private Integer sourceSignedCo;
	private Integer targetSignedCo;
	private Integer newSrId;
	private String currency;
	private String vendorCode;
	private String description;
	private String poNum;
	private String createUser;
	private String rptType;
	private String genType;
	private String groupType;
	private String invcLegalNo;
	private String cnLegalNo;
	private Integer custInvoiceHeaderId;
	private String custInvcLegalNo;
	private String custCnLegalNo;
	private String region;
	private BigDecimal matchQty;
	public boolean isTax() {
		return (this.invcDtlDescription == null || this.invcDtlDescription.startsWith("Tax"));
	}
	public boolean isAutoGen() {
		return ((this.rptType != null && "CN".equals(this.rptType)) || this.genType == null || this.genType.trim().length() == 0 || this.genType.equals("Recurring"));
	}
	public boolean isAutoGenNonTax() {
		return (isAutoGen() && !isTax());
	}

}
