package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UnlockGroupResponse {

	@JsonProperty("additionalProp1")
	private String additionalProp1;

	@JsonProperty("additionalProp2")
	private String additionalProp2;

	@JsonProperty("additionalProp3")
	private String additionalProp3;

}
