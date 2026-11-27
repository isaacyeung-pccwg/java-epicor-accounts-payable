package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorVoidLegalNumberRequest {

	@JsonProperty("ipInvoiceNum")
	private String ipInvoiceNum;

	@JsonProperty("ipVoidedReason")
	private String ipVoidedReason;

	@JsonProperty("ipVendorNum")
	private Integer ipVendorNum;

}
