package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class APInvGrp {
    @JsonProperty("Company")
    private String company;
    @JsonProperty("GroupID")
    private String groupID;
    @JsonProperty("CreatedBy")
    private String createdBy;
    @JsonProperty("FiscalYear")
    private Integer fiscalYear;
    @JsonProperty("FiscalPeriod")
    private Integer fiscalPeriod;
    @JsonProperty("ActiveUserID")
    private String activeUserID;
    @JsonProperty("PostErrorLog")
    private String postErrorLog;
    @JsonProperty("PostInProcess")
    private Boolean postInProcess;
    @JsonProperty("ApplyDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date applyDate;
    @JsonProperty("FiscalYearSuffix")
    private String fiscalYearSuffix;
    @JsonProperty("FiscalCalendarID")
    private String fiscalCalendarID;
    @JsonProperty("SysRevID")
    private Integer sysRevID;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("IsBOE")
    private Boolean isBOE;
    @JsonProperty("BaseTotal")
    private Double baseTotal;
    @JsonProperty("DispPostErrorLog")
    private String dispPostErrorLog;
    @JsonProperty("GenLegalNumsEnabled")
    private Boolean genLegalNumsEnabled;
    @JsonProperty("BitFlag")
    private Integer bitFlag;
    @JsonProperty("RowMod")
    private String rowMod;
}
