package com.pccwglobal.epicor.proxy.vo.epicor.baq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class ExecuteByIDRequest {
    @JsonProperty("queryID")
    private String queryID;
    @JsonProperty("executionParams")
    private ExecuteByIDExecutionParams executionParams;
}
