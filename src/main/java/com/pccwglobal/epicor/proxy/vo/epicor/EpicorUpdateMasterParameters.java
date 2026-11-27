package com.pccwglobal.epicor.proxy.vo.epicor;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorUpdateMasterParameters {

	@JsonProperty("ds")
	private EpicorUpdateMasterDs ds;

	@JsonProperty("grpTotalInvAmt")
	private BigDecimal grpTotalInvAmt;

	@JsonProperty("requiresUserInput")
	private Boolean requiresUserInput;

	@JsonProperty("opMessage")
	private String opMessage;

	@JsonProperty("opMsgChkBankRef")
	private String opMsgChkBankRef;

	@JsonProperty("opChkRevMsg")
	private String opChkRevMsg;

	@JsonProperty("lEnableGenLegalNum")
	private Boolean lEnableGenLegalNum;

	@JsonProperty("lUpdateRan")
	private Boolean lUpdateRan;

	@JsonProperty("opDUAMsg")
	private String opDUAMsg;

}
