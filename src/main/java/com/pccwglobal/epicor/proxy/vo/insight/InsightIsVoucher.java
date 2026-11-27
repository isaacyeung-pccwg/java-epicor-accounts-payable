package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightIsVoucher {

	private boolean isInsert;
	private Integer id;
	private Integer invoiceId;
	private Integer paymentSeq;
	private String paymentCode;
	private String voucherNum;
	private String dmNum;
	private Date applyDate;
	private BigDecimal voucherAmt;
	private BigDecimal dmAmt;
	private String notes;
	private String createUser;
	private Date createDate;
	private String lastUpdUser;
	private Date lastUpdDate;

}
