package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class InsightECVoucherHeader {
    private Integer id;
    private String ecRefNo;
    private Date applyDate;
    private Date dueDate;
    private Date invoiceDate;
    private String vendorCode;
    private String paymentCode;
    private String description;
    private String currencyCode;
    private String company;
    private BigDecimal totalAmt;
    private Boolean isHandshaked;
    private String invoiceNo;
    private String createdBy;
    private Date createdDate;
    private String updatedBy;
    private Date updatedDate;
    private Date handshakeDate;
    private List<InsightECVoucherDetail> details = new ArrayList<>();
}
