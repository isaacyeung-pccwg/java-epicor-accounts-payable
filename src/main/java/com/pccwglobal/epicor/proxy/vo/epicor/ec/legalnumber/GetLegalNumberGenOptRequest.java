package com.pccwglobal.epicor.proxy.vo.epicor.ec.legalnumber;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetLegalNumberGenOptRequest {
    @JsonProperty("inGroupID")
    private String inGroupID;
    @JsonProperty("inVendor")
    private Integer inVendor;
    @JsonProperty("inInvNum")
    private String inInvNum;
    @JsonProperty("ds")
    private GetLegalNumberGenOptDs ds;
}
