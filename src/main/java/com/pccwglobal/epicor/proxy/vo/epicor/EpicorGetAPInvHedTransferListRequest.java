package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class EpicorGetAPInvHedTransferListRequest {

	@JsonProperty("ds")
	private EpicorTransferAPInvoicesDs ds;

	@JsonProperty("GroupID")
	private String groupID;

}
