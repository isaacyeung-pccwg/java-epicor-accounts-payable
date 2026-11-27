package com.pccwglobal.epicor.proxy.vo.epicor.ec.legalnumber;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetLegalNumberGenOptDs {
    @JsonProperty("LegalNumGenOpts")
    private List<LegalNumGenOpt> legalNumGenOpts;
}
