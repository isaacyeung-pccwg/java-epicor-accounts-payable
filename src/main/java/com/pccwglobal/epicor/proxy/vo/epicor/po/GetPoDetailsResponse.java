package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class GetPoDetailsResponse {

    @JsonProperty("value")
    List<PoDetail> details = new ArrayList<>();

    public List<PoDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PoDetail> details) {
        this.details = details;
    }
}
