package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightIsMatchCI {

	private boolean isInsert;
	private Integer id;
	private Integer invLineId;
	private Integer costItemId;
	private BigDecimal quantity;
	private BigDecimal amount;
	private String glCode;
	private Integer voucherId;
	private Integer voucherLine;
	private Integer originalInvoiceId;
	private Integer originalInvLineId;
	private String createUser;
	private Date createDate;
	private String lastUpdUser;
	private Date lastUpdDate;

}
