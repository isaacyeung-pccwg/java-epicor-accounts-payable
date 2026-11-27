package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorCurrency {
	@JsonProperty("Currency_Company")
	private String company;
	@JsonProperty("Currency_CurrencyCode")
	private String code;
	@JsonProperty("Currency_BaseCurr")
	private Boolean isBaseCurr;
}
