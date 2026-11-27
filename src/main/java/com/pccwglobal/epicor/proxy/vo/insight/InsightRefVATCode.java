package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class InsightRefVATCode {

	private Integer id;
	private String taxCode;
	private String englishName;
	private BigDecimal rate;
	private BigDecimal reverseRate;
	private BigDecimal nonDeductRate;
	private String taxAccount;
	private String reverseTaxAccount;
	private String nonDeductAccount;
	private Integer signedCo;
	private String aliasTaxCode;

}
