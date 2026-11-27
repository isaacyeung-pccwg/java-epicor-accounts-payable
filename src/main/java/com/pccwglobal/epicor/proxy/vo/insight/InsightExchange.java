package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;

public class InsightExchange {
    private String fromCurr;
    private String toCurr;
    private BigDecimal rate;

    public String getFromCurr() {
        return fromCurr;
    }

    public void setFromCurr(String fromCurr) {
        this.fromCurr = fromCurr;
    }

    public String getToCurr() {
        return toCurr;
    }

    public void setToCurr(String toCurr) {
        this.toCurr = toCurr;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
}
