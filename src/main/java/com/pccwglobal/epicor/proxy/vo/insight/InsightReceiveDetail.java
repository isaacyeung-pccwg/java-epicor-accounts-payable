package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class InsightReceiveDetail {
    private Integer ciId;
    private Integer reqDetailId;
    private String poNum;
    private String itemCode;
    private String make;
    private String modelNum;
    private String partNum;
    private String serialNum;
    private Date readyDate;
    private Date startDate;
    private Date endDate;
    private String vendorDocNum;
    private String vendorCircuitId;
    private String pccwServiceId;
    private Date termDate;
    private Date receiveDate;
    private BigDecimal receiveQty;
    private Date dateFrom;
    private Date dateTo;
    private String orderType;
    private Integer prevId;
}
