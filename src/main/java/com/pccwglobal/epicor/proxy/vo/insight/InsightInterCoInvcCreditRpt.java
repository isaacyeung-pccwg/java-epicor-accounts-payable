package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class InsightInterCoInvcCreditRpt {

	private Integer id;
	private String rptType;
	private String genType;
	private Integer year;
	private Integer month;
	private Integer custYear;
	private Integer custMonth;
	private String groupType;
	private Integer salesId;
	private Integer custSrId;
	private Integer invoiceHeaderId;
	private Integer custInvoiceHeaderId;
	private String invcLegalNo;
	private String custInvcLegalNo;
	private Integer creditNoteNo;
	private Integer custCreditNoteNo;
	private String cnLegalNo;
	private String custCnLegalNo;
	private String isNo;
	private String custIsNo;
	private String region;
	private Integer signedCo;
	private Integer custSignedCo;
	private String paidType;
	private BigDecimal charge;
	private String taxRate;
	private String description;
	private Integer interCoServOrderId;
	private Integer interCoNetCoServOrderId;
	private String interCoServOrderType;
	private Integer newReqId;
	public boolean isTax() {
		return (this.description != null && this.description.startsWith("Tax"));
	}
	public boolean isAutoGenNonTax() {
		return ((this.genType == null || this.genType.trim().length() == 0 || this.genType.equals("Recurring")) && (this.description == null || !this.description.startsWith("Tax")));
	}

}
