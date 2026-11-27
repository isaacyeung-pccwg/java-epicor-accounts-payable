package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorLegalNumRequest {

	@JsonProperty("inGroupID")
	private String inGroupID;

	@JsonProperty("inVendor")
	private Integer inVendor;

	@JsonProperty("inInvNum")
	private String inInvNum;

    @JsonProperty("ds")
	private EpicorLegalNumDsIn ds;

}
