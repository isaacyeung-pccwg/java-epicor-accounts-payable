package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateMasterDs {

    @JsonProperty("APInvExp")
    private List<APInvExp> aPInvExp = null;
    @JsonProperty("APInvExpTGLC")
    private List<APInvExpTGLC> aPInvExpTGLC = null;
}
