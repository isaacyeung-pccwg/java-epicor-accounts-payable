package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class InsightInterCoServOrderTaxConfig {

	private Integer id;
	private Integer signedCo;
	private String taxCode;
	private BigDecimal taxRate;
	private Integer defaultFlag;

}
