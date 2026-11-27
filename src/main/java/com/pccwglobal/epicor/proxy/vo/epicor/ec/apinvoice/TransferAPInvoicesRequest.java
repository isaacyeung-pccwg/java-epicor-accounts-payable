package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class TransferAPInvoicesRequest {
    @JsonProperty("TransferGroupID")
    private String transferGroupID;
    @JsonProperty("currentGroupID")
    private String currentGroupID;
    @JsonProperty("ds")
    private APInvHedListTableset ds;
}
