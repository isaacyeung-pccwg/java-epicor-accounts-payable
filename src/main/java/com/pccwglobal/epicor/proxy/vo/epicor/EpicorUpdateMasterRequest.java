package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorUpdateMasterRequest {

    @JsonProperty("ds")
	private EpicorUpdateMasterDs ds;

	@JsonProperty("cGroupID")
	private String cGroupID;

	@JsonProperty("cTableName")
	private String cTableName;

	@JsonProperty("runChkCPay")
	private Boolean runChkCPay;

	@JsonProperty("runChkBankRef")
	private Boolean runChkBankRef;

	@JsonProperty("runChkRevChrg")
	private Boolean runChkRevChrg;

	@JsonProperty("suppressUserPrompts")
	private Boolean suppressUserPrompts;

}
