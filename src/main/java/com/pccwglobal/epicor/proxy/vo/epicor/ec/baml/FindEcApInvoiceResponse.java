package com.pccwglobal.epicor.proxy.vo.epicor.ec.baml;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.pccwglobal.epicor.proxy.vo.epicor.baq.ExecuteByIDReturnObj;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FindEcApInvoiceResponse {
    @JsonProperty("returnObj")
    private ExecuteByIDReturnObj<FindEcApInvoiceResult> returnObj;
}
