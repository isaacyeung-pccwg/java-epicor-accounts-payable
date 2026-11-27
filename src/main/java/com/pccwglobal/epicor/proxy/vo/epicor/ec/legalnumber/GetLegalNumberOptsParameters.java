package com.pccwglobal.epicor.proxy.vo.epicor.ec.legalnumber;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetLegalNumberOptsParameters {
    @JsonProperty("ds")
    private GetLegalNumberGenOptDs ds;
}
