package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InsightPurchaseRequestDetail {
    private Integer id;
    private Integer reqId;
    private Integer lineNum;
    private String itemCode;
    private String description;
    private String partNum;
    private BigDecimal unitCost;
    private BigDecimal quantity;
    private String orderType;
    private Integer prevCostItemId;
}
