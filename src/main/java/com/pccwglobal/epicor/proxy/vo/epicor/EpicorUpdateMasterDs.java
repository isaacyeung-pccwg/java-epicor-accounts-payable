package com.pccwglobal.epicor.proxy.vo.epicor;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorUpdateMasterDs {

	@JsonProperty("APInvDtl")
	private List<EpicorAPInvoiceDetail> aPInvDtl;

	@JsonProperty("APInvExp")
	private List<EpicorAPInvoiceExp> aPInvExp;

	@JsonProperty("APInvExpTGLC")
	private List<EpicorAPInvoiceExpTGLC> aPInvExpTGLC;
	
}
