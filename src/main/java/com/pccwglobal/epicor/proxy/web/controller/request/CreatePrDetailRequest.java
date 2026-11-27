package com.pccwglobal.epicor.proxy.web.controller.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreatePrDetailRequest {
    private Integer reqId;
    private Integer lineNum;
    private String orderType;
    private Integer prevCostItemId;
    private String srNum;
    private String projectNum;
    private String costCat;
    private String costSubcat;
    private String nomenclate;
    private String reachCost;
    private String itemCode;
    private String description;
    private String uom;
    private BigDecimal unitCost;
    private BigDecimal quantity;
    private Integer billingPeriod;
    private Integer termNoticeDay;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date startDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date endDate;
    private String popId;
    private String aendAddr;
    private String bendAddr;
    private String ccc;
    private String woNum;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date vendorDate;
    private String make;
    private String modelNum;
    private String partNum;
    private Integer prevPrLineId;
    private String budgetType;
    private String popIdBend;
    private String bandwidth;
    private String bandwidthByMi;
    private String halfCircuit;
    private String isProtected;
    private String miuPointUnit;
    private BigDecimal miuPointAmt;
    private String costNature;
    private BigDecimal costSaving;
    private String productCode;
}
