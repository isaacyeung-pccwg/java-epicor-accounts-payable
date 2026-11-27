package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightIsMatchReceipt {

	private Integer id;
	private Integer ciMatchId;
	private Integer receiptId;
	private BigDecimal matchQty;
	private String createUser;
	private Date createDate;
	private String lastUpdUser;
	private Date lastUpdDate;

}
