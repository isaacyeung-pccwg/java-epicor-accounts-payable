package com.pccwglobal.epicor.proxy.vo.epicor;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorAPInvoiceExp {

	@JsonProperty("Company")
	private String company;

	@JsonProperty("VendorNum")
	private Integer vendorNum;

	@JsonProperty("InvoiceNum")
	private String invoiceNum;

	@JsonProperty("InvoiceLine")
	private Integer invoiceLine;

	@JsonProperty("InvExpSeq")
	private Integer invExpSeq;

	@JsonProperty("GroupID")
	private String groupID;

	@JsonProperty("APInvExpTGLCs")
	private List<EpicorAPInvoiceExpTGLC> aPInvExpTGLCs;

}
