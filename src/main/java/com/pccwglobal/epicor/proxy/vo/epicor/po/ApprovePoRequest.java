package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApprovePoRequest {
    @JsonProperty("Company")
    private String company = "159736";

    @JsonProperty("ApprovalStatus")
    private String approvalStatus;

    @JsonProperty("Approve")
    private Boolean readyToApprove;

    @JsonProperty("ApprovedBy")
    private String approvedBy;

    @JsonProperty("ApprovedDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date approvedDate;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Boolean getReadyToApprove() {
        return readyToApprove;
    }

    public void setReadyToApprove(Boolean readyToApprove) {
        this.readyToApprove = readyToApprove;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public Date getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(Date approvedDate) {
        this.approvedDate = approvedDate;
    }
}
