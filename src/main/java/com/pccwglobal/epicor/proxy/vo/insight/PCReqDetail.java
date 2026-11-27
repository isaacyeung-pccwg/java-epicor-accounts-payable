package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PCReqDetail {
    private Integer id;
    private Integer reqId;
    private Integer lineNum;
    private Integer budgetItemId;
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
    private Integer evergreenFlag;
    private Integer billingPeriod;
    private Integer termNoticeDay;
    private Date startDate;
    private Date endDate;
    private String popId;
    private String aendAddr;
    private String bendAddr;
    private String glCode;
    private String ccc;
    private String woNum;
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
