package com.pccwglobal.epicor.proxy.vo.insight;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.math.BigDecimal;

@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class InsightPoHeader {
    private String poNum;
    private String orderDate;
    private String type;
    private InsightVendor vendor;
    private BigDecimal totalTax;
    private BigDecimal totalCharges;
    private BigDecimal totalMiscCharges;
    private BigDecimal totalOrder;
    private String buyerName;

    public String getPoNum() {
        return poNum;
    }

    public void setPoNum(String poNum) {
        this.poNum = poNum;
    }

    public InsightVendor getVendor() {
        return vendor;
    }

    public void setVendor(InsightVendor vendor) {
        this.vendor = vendor;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getTotalTax() {
        return totalTax;
    }

    public void setTotalTax(BigDecimal totalTax) {
        this.totalTax = totalTax;
    }

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public void setTotalCharges(BigDecimal totalCharges) {
        this.totalCharges = totalCharges;
    }

    public BigDecimal getTotalMiscCharges() {
        return totalMiscCharges;
    }

    public void setTotalMiscCharges(BigDecimal totalMiscCharges) {
        this.totalMiscCharges = totalMiscCharges;
    }

    public BigDecimal getTotalOrder() {
        return totalOrder;
    }

    public void setTotalOrder(BigDecimal totalOrder) {
        this.totalOrder = totalOrder;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }
}
