package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.StringJoiner;

public class InsightPurchaseRequestHeader {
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
    private String shipToLocCity;
    private String shipToLocState;
    private String shipToLocZip;
    private String termsCode;
    private String vendorCode;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSignedCo() {
        return signedCo;
    }

    public void setSignedCo(Integer signedCo) {
        this.signedCo = signedCo;
    }

    public String getCostType() {
        return costType;
    }

    public void setCostType(String costType) {
        this.costType = costType;
    }

    public String getPoNum() {
        return poNum;
    }

    public void setPoNum(String poNum) {
        this.poNum = poNum;
    }

    public Integer getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(Integer currentStep) {
        this.currentStep = currentStep;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getExRateUsd() {
        return exRateUsd;
    }

    public void setExRateUsd(BigDecimal exRateUsd) {
        this.exRateUsd = exRateUsd;
    }

    public String getPoLoc() {
        return poLoc;
    }

    public void setPoLoc(String poLoc) {
        this.poLoc = poLoc;
    }

    public String getShipToLoc() {
        return shipToLoc;
    }

    public void setShipToLoc(String shipToLoc) {
        this.shipToLoc = shipToLoc;
    }

    public String getShipToLocAddr1() {
        return shipToLocAddr1;
    }

    public void setShipToLocAddr1(String shipToLocAddr1) {
        this.shipToLocAddr1 = shipToLocAddr1;
    }

    public String getShipToLocAddr2() {
        return shipToLocAddr2;
    }

    public void setShipToLocAddr2(String shipToLocAddr2) {
        this.shipToLocAddr2 = shipToLocAddr2;
    }

    public String getShipToLocAddr3() {
        return shipToLocAddr3;
    }

    public void setShipToLocAddr3(String shipToLocAddr3) {
        this.shipToLocAddr3 = shipToLocAddr3;
    }

    public String getShipToLocAddr4() {
        return shipToLocAddr4;
    }

    public void setShipToLocAddr4(String shipToLocAddr4) {
        this.shipToLocAddr4 = shipToLocAddr4;
    }

    public String getShipToLocAddr5() {
        return shipToLocAddr5;
    }

    public void setShipToLocAddr5(String shipToLocAddr5) {
        this.shipToLocAddr5 = shipToLocAddr5;
    }

    public String getShipToLocCity() {
        return shipToLocCity;
    }

    public void setShipToLocCity(String shipToLocCity) {
        this.shipToLocCity = shipToLocCity;
    }

    public String getShipToLocState() {
        return shipToLocState;
    }

    public void setShipToLocState(String shipToLocState) {
        this.shipToLocState = shipToLocState;
    }

    public String getShipToLocZip() {
        return shipToLocZip;
    }

    public void setShipToLocZip(String shipToLocZip) {
        this.shipToLocZip = shipToLocZip;
    }

    public String getTermsCode() {
        return termsCode;
    }

    public void setTermsCode(String termsCode) {
        this.termsCode = termsCode;
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", InsightPurchaseRequestHeader.class.getSimpleName() + "[", "]")
                .add("id=" + id)
                .add("costType='" + costType + "'")
                .add("poNum='" + poNum + "'")
                .add("currentStep=" + currentStep)
                .add("currency='" + currency + "'")
                .add("exRateUsd=" + exRateUsd)
                .add("poLoc='" + poLoc + "'")
                .add("shipToLoc='" + shipToLoc + "'")
                .add("shipToLocAddr1='" + shipToLocAddr1 + "'")
                .add("shipToLocAddr2='" + shipToLocAddr2 + "'")
                .add("shipToLocAddr3='" + shipToLocAddr3 + "'")
                .add("shipToLocAddr4='" + shipToLocAddr4 + "'")
                .add("shipToLocAddr5='" + shipToLocAddr5 + "'")
                .add("shipToLocCity='" + shipToLocCity + "'")
                .add("shipToLocState='" + shipToLocState + "'")
                .add("shipToLocZip='" + shipToLocZip + "'")
                .add("termsCode='" + termsCode + "'")
                .add("vendorCode='" + vendorCode + "'")
                .toString();
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }

}
