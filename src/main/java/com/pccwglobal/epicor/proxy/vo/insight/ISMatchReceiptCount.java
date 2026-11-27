package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.util.Date;

@Data
public class ISMatchReceiptCount {
    private Integer count;
    private Date maxDateTo;
}
