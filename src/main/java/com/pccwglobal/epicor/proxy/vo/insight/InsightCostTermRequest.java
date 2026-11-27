package com.pccwglobal.epicor.proxy.vo.insight;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonAutoDetect
public class InsightCostTermRequest {
    private Integer id;
    private Integer signedCo;
    private String costType;
    private String poNum;
    private Integer currentStep;
    private String currency;
    private BigDecimal exRateUsd;
    private String poLoc;
    private String shipToLoc;
    private String shipToLocAddr1;
    private String shipToLocAddr2;
    private String shipToLocAddr3;
    private String shipToLocAddr4;
    private String shipToLocAddr5;
    private String vendorCode;
    private BigDecimal unitCost;
    private BigDecimal quantity;
    private String itemCode;
    private String srNum;
    private String projectNum;
    private String description;
}
