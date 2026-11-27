package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class InsightPcActFlow {

	private Integer id;
	private String levelInd;
	private Integer referenceID;
	private Integer sequence;
	private String role;
	private String actionUser;
	private String statusName;
	private BigDecimal amount1;
	private BigDecimal amount2;
	private String filter1;

}
