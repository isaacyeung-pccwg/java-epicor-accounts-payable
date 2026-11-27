package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightInterCoServOrderIs {

	private Integer id;
	private String invcLegalNo;
	private Integer invoiceId;
	private BigDecimal invoiceAmount;
	private BigDecimal unmatchedAmount;
	private String invoiceStatus;
	private Integer invCurrentStep;
	private Integer signedCo;
	private String currency;
	private Date createDate;
	private Date lastUpdateDate;

}
