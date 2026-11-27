package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvoiceTableset {
    @JsonProperty("APInvHed")
    private List<APInvHed> apInvHed;
    @JsonProperty("APInvExp")
    private List<APInvExp> apInvExp;
    @JsonProperty("APInvExpTGLC")
    private List<APInvExpTGLC> apInvExpTGLCs;
}
