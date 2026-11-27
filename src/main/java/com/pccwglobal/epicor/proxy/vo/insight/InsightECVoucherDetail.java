package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class InsightECVoucherDetail {
    private Integer id;
    private Integer headerId;
    private Integer sequence;
    private BigDecimal qtyOrdered;
    private BigDecimal unitPrice;
    private String glCode;
    private String description;
    private String createdBy;
    private Date createdDate;
    private String updatedBy;
    private Date updatedDate;
}
