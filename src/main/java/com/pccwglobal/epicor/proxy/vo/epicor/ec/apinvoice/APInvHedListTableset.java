package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class APInvHedListTableset {
    @JsonProperty("APInvHedList")
    private List<APInvHed> apInvHedList;
    @JsonProperty("APInvHedTransferList")
    private List<APInvHedTransfer> apInvHedTransferList;
}

