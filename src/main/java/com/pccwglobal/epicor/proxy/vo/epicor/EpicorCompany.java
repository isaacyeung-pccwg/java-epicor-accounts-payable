package com.pccwglobal.epicor.proxy.vo.epicor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorCompany {
    @JsonProperty("Company1")
    private String company;
    @JsonProperty("Name")
    private String name;
    @JsonProperty("BaseCurrCode")
    private String baseCurrCode;
}
