package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateMasterRequest {
    @JsonProperty("cGroupID")
    private String cGroupID;
    @JsonProperty("cTableName")
    private String cTableName;
    @JsonProperty("runChkCPay")
    private Boolean runChkCPay = false;
    @JsonProperty("runChkBankRef")
    private Boolean runChkBankRef = false;
    @JsonProperty("runChkRevChrg")
    private Boolean runChkRevChrg = false;
    @JsonProperty("suppressUserPrompts")
    private Boolean suppressUserPrompts = false;
    @JsonProperty("ds")
    private APInvoiceTableset ds;
}
