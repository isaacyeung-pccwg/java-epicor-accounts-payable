package com.pccwglobal.epicor.proxy.vo.epicor.vendor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetByVendIDResponse {
    @JsonProperty("returnObj")
    private GetByVendIDReturnObj returnObj;
}
