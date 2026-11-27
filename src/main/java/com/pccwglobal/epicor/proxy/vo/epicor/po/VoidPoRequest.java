package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VoidPoRequest {
    @JsonProperty("Company")
    private String company = "159736";

    @JsonProperty("Approve")
    private Boolean readyToApprove;

    @JsonProperty("VoidOrder")
    private Boolean voidOrder;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public Boolean getReadyToApprove() {
        return readyToApprove;
    }

    public void setReadyToApprove(Boolean readyToApprove) {
        this.readyToApprove = readyToApprove;
    }

    public Boolean getVoidOrder() {
        return voidOrder;
    }

    public void setVoidOrder(Boolean voidOrder) {
        this.voidOrder = voidOrder;
    }
}
