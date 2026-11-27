package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
public class ReceiptLog {
    private Integer ciId;
    private Date receiveDate;
    private BigDecimal receiveQty;
    private Date dateFrom;
    private Date dateTo;
    private Integer confirmFlag;
}
