package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.GLDataClient;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata.ExportGLDataResult;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class GLDataServiceImpl implements GLDataService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    GLDataClient glDataClient;

    @Override
    public String exportGlData(Integer year, Integer period, Boolean isHKD) {
        logger.info("exportGlData");
        List<ExportGLDataResult> results = glDataClient.exportGLData(year, period, isHKD);

        StringBuffer sb = new StringBuffer();
        Formatter formatter = new Formatter(sb, Locale.US);

        logger.info("size = {}", results.size());
        Integer count = 0;
        for (ExportGLDataResult result : results) {
            if (result.getGLJrnDtlCompany() != null && result.getGLJrnDtlCompany().length() == 3) {

                if ((isHKD && !StringUtils.equals(result.getCurrencyCurrencyID(), "HKD"))
                        || (!isHKD && StringUtils.equals(result.getCurrencyCurrencyID(), "HKD"))) {
                    continue;
                }

                formatter.format("%1$-10.10s", "BTN_" + result.getGLJrnDtlSourceModule());
                formatter.format("%1$-8.8s", getJournalDateString(result.getGLJrnDtlJEDate()));
                formatter.format("%1$-6.6s", "");
                formatter.format("%1$-4.4s", "");
                formatter.format("%1$-2.2s", "");
                sb.append(" ");
                String workOrderNo = StringUtils.isNotBlank(result.getAPInvDtlPartNum()) ? result.getAPInvDtlPartNum() : "99999999";
                formatter.format("%1$-8.8s", workOrderNo);
                formatter.format("%1$-4.4s", " ");
                formatter.format("%1$-10.10s", result.getGLJrnDtlSegValue1() + "-" + result.getGLJrnDtlSegValue2());
                formatter.format("%1$-3.3s", result.getGLJrnDtlCurrencyCode());
                sb.append(" ");
                BigDecimal amount = result.getGLJrnDtlCreditAmount().compareTo(result.getGLJrnDtlDebitAmount()) >= 0 ?
                        result.getGLJrnDtlCreditAmount() : result.getGLJrnDtlDebitAmount();
                formatter.format("%1$-15.15s", amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP));
                sb.append(" ");
                sb.append("1");
                BigDecimal bookedAmount = result.getGLJrnDtlBookCreditAmount().compareTo(result.getGLJrnDtlBookDebitAmount()) >= 0 ?
                        result.getGLJrnDtlBookCreditAmount() : result.getGLJrnDtlBookDebitAmount();
                formatter.format("%1$-15.15s", bookedAmount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP));
                sb.append(" ");
                sb.append("1");
                formatter.format("%1$-6.6s", "");
                formatter.format("%1$-30.30s", result.getGLJrnDtlDescription());
                String creditDebit = result.getGLJrnDtlBookCreditAmount().compareTo(result.getGLJrnDtlBookDebitAmount()) >= 0 ? "C" : "D";
                formatter.format("%1$-1.1s", creditDebit);

                String custOrVendorId =
                        StringUtils.firstNonBlank(
                                result.getCustomerCustID(),
                                result.getCustomerCashDtlCustID(),
                                result.getCustomerInvcDtlCustID(),
                                result.getCustomerInvcHeadCustID(),
                                result.getVendorVendorID(),
                                result.getVendorAPInvExpVendorID(),
                                result.getVendorAPInvHedVendorID(),
                                result.getVendorAPTranVendorID());

                String curAmtString =
                        (result.getGLJrnDtlBookCreditAmount().compareTo(result.getGLJrnDtlBookDebitAmount()) >= 0 ?
                                result.getGLJrnDtlBookCreditAmount().multiply(BigDecimal.valueOf(-1)) :
                                result.getGLJrnDtlBookDebitAmount())
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString();

                String circuitId = "";
                if (StringUtils.isNotBlank(result.getInvcDtlXPartNum())) {
                    String[] xPartNumStrings = result.getInvcDtlXPartNum().split(",");
                    circuitId = xPartNumStrings[0];
                }

                formatter.format("%1$-150.150s",
                        String.format("CUSCD:%s, VOUNO:%s, CCTID:%s, REGCO:%s, CURCD:%s, CURAMT:%s, PRDCD:%s",
                                custOrVendorId != null ? custOrVendorId : "",
                                StringUtils.equals(result.getGLJrnDtlSourceModule(), "AP") ? result.getGLJrnDtlLegalNumber() : "",
                                circuitId,
                                result.getGLJrnDtlCompany() + "-00000",
                                result.getGLJrnDtlCurrencyCode(),
                                curAmtString,
                                result.getGLJrnDtlSegValue2()
                        ));
                formatter.format("%1$-9.9s", result.getGLJrnDtlCompany() + "-00000");
                formatter.format("%1$-16.16s", StringUtils.isNotBlank(result.getGLJrnDtlLegalNumber()) ? result.getGLJrnDtlLegalNumber() : result.getGLJrnDtlJournalNum());
                formatter.format("%1$-5.5s", result.getGLJrnDtlJournalLine());
                sb.append(" ");
                formatter.format("%1$-4.4s", "0000");
                formatter.format("%1$-8.8s", StringUtils.isNotBlank(result.getApInvDtlTaxCatID()) ? result.getApInvDtlTaxCatID() : "");
                sb.append("0 \n");
                count++;
            }
        }
        SimpleDateFormat trailerDateFormat = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat trailerTimeFormat = new SimpleDateFormat("HH:mm");
        Date now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong")).getTime();
        sb.append(trailerDateFormat.format(now)).append(",").append(trailerTimeFormat.format(now)).append(",").append(count).append("\n");
        return sb.toString();
    }

    private String getJournalDateString(Date jeDate) {
        DateFormat df = new SimpleDateFormat("ddMMyyyy");
        Calendar jeDateCal = Calendar.getInstance();
        jeDateCal.setTime(jeDate);
        jeDateCal.set(Calendar.DAY_OF_MONTH, jeDateCal.getActualMaximum(Calendar.DAY_OF_MONTH));
        return df.format(jeDateCal.getTime());
    }

    @Autowired
    public void setGlDataClient(GLDataClient glDataClient) {
        this.glDataClient = glDataClient;
    }
}
