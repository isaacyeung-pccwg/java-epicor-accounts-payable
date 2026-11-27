package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.GLDataClient;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.gldata.ExportGLDataResult;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoHeader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GLDataServiceImplTest {

    @Mock
    GLDataClient glDataClient;

    @InjectMocks
    GLDataServiceImpl glDataService = new GLDataServiceImpl();


    String getFirstLine(String content) {
        return new BufferedReader(new StringReader(content)).lines().findFirst().orElse("");
    }

    @Test
    void exportGlDataAPInvoice() throws ParseException {
//        final Integer year = 2021;
//        final Integer period = 12;
//        final Boolean isHKD = true;
//        ExportGLDataResult result = new ExportGLDataResult();
//        result.setGLJrnDtlBookCreditAmount(BigDecimal.valueOf(200));
//        result.setGLJrnDtlBookDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlCompany("010");
//        result.setGLJrnDtlCreditAmount(BigDecimal.valueOf(200));
//        result.setGLJrnDtlCurrencyCode("HKD");
//        result.setGLJrnDtlDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlDescription("AP Inv: Courier svc, 1-5Dec2021");
//        result.setGLJrnDtlFiscalPeriod(period);
//        result.setGLJrnDtlFiscalYear(year);
//        result.setGLJrnDtlLegalNumber("PVO00000015");
//        result.setGLJrnDtlJournalCode("PJ");
//        result.setGLJrnDtlJournalLine(1);
//        result.setGLJrnDtlJournalNum(1);
//        result.setGLJrnDtlAPInvoiceNum("104");
//        result.setGLJrnDtlARInvoiceNum(0);
//        result.setGLJrnDtlCheckNum(0);
//        result.setGLJrnDtlCRHeadNum(0);
//        result.setGLJrnDtlJEDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-15"));
//        result.setGLJrnDtlPosted(true);
//        result.setGLJrnDtlPostedDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-15"));
//        result.setGLJrnDtlSegValue1("32101");
//        result.setGLJrnDtlSegValue2("0000");
//        result.setGLJrnDtlSegValue3("000000000");
//        result.setGLJrnDtlSegValue4("");
//        result.setGLJrnDtlSegValue5("");
//        result.setGLJrnDtlSegValue6("");
//        result.setVendorName("DHL Express (Hong Kong) Ltd.");
//        result.setVendorVendorID("VN0427");
//        result.setGLJrnDtlSourceModule("AP");
//        result.setAPInvDtlDocUnitCost(BigDecimal.valueOf(200));
//        when(glDataClient.exportGLData(eq(year), eq(period), eq(isHKD))).thenReturn(Arrays.asList(result));
//
//        String actualResult = getFirstLine(glDataService.exportGlData(year, period, isHKD));
//        String expectedResult = "BTN_AP    15012021             99999999    32101-0000HKD 20000           120000           1      AP Inv: Courier svc, 1-5Dec202CCUSCD:VN0427, VOUNO:PVO00000015, CCTID:, REGCO:010-00000, CURCD:HKD, CURAMT:200.00, PRDCD:0000                                                        010-000001               1     0000        0 ";
//        assertEquals(expectedResult, actualResult);
    }

    @Test
    void exportGlDataARInvoice() throws ParseException {
//        final Integer year = 2021;
//        final Integer period = 12;
//        final Boolean isHKD = true;
//        ExportGLDataResult result = new ExportGLDataResult();
//        result.setGLJrnDtlBookCreditAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlBookDebitAmount(BigDecimal.valueOf(1));
//        result.setGLJrnDtlCompany("010");
//        result.setGLJrnDtlCreditAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlCurrencyCode("HKD");
//        result.setGLJrnDtlDebitAmount(BigDecimal.valueOf(1));
//        result.setGLJrnDtlDescription("AR Inv : From 2019-01-03 To 2019-01-31,CHI059-140453-FIR,,I001362/21");
//        result.setGLJrnDtlFiscalPeriod(period);
//        result.setGLJrnDtlFiscalYear(year);
//        result.setGLJrnDtlLegalNumber("20211034");
//        result.setGLJrnDtlJournalCode("SJ");
//        result.setGLJrnDtlJournalLine(2);
//        result.setGLJrnDtlJournalNum(2);
//        result.setGLJrnDtlARInvoiceNum(100792);
//        result.setGLJrnDtlCheckNum(0);
//        result.setGLJrnDtlCRHeadNum(0);
//        result.setGLJrnDtlJEDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-1"));
//        result.setGLJrnDtlPosted(true);
//        result.setGLJrnDtlPostedDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-10"));
//        result.setGLJrnDtlSegValue1("33101");
//        result.setGLJrnDtlSegValue2("0000");
//        result.setGLJrnDtlSegValue3("000000000");
//        result.setGLJrnDtlSegValue4("");
//        result.setGLJrnDtlSegValue5("");
//        result.setGLJrnDtlSegValue6("");
//        result.setInvcHeadCurrencyCode("HKD");
//        result.setInvcHeadDocInvoiceAmt(BigDecimal.valueOf(-1.000));
//        result.setCustomerCustID("D003015");
//        result.setCustomerName("3 Wells Watch Industries Ltd");
//        result.setInvcDtl1DocUnitPrice(BigDecimal.valueOf(1));
//        result.setInvcDtl1LineDesc("Service Termination on 2019-01-02 - Adjustment From 2019-01-03 To 2019-01-31 I001362/21");
//        result.setInvcDtl1XPartNum("CHI059-140453-FIR, CHI059.2099.HK.19");
//        result.setGLJrnDtlSourceModule("AR");
//        when(glDataClient.exportGLData(eq(year), eq(period), eq(isHKD))).thenReturn(Arrays.asList(result));
//
//        String actualResult = getFirstLine(glDataService.exportGlData(year, period, isHKD));
//        String expectedResult = "BTN_AR    01012021             99999999    33101-0000HKD 100             1100             1      AR Inv : From 2019-01-03 To 20DCUSCD:D003015, VOUNO:, CCTID:CHI059-140453-FIR, REGCO:010-00000, CURCD:HKD, CURAMT:1.00, PRDCD:0000                                                   010-000002               2     0000        0 ";
//        assertEquals(expectedResult, actualResult);
    }

    @Test
    void exportGlDataAPPayment() throws ParseException {
//        final Integer year = 2021;
//        final Integer period = 12;
//        final Boolean isHKD = true;
//        ExportGLDataResult result = new ExportGLDataResult();
//        result.setGLJrnDtlBookCreditAmount(BigDecimal.valueOf(19849.71));
//        result.setGLJrnDtlBookDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlCompany("010");
//        result.setGLJrnDtlCreditAmount(BigDecimal.valueOf(19849.71));
//        result.setGLJrnDtlCurrencyCode("HKD");
//        result.setGLJrnDtlDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlDescription("AP Paym: 50000001 Etisalat");
//        result.setGLJrnDtlFiscalPeriod(period);
//        result.setGLJrnDtlFiscalYear(year);
//        result.setGLJrnDtlLegalNumber("PY00000025");
//        result.setGLJrnDtlJournalCode("CD");
//        result.setGLJrnDtlJournalLine(1);
//        result.setGLJrnDtlJournalNum(1);
//        result.setGLJrnDtlARInvoiceNum(0);
//        result.setGLJrnDtlCheckNum(50000001);
//        result.setGLJrnDtlCRHeadNum(0);
//        result.setGLJrnDtlJEDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-14"));
//        result.setGLJrnDtlPosted(true);
//        result.setGLJrnDtlPostedDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-15"));
//        result.setGLJrnDtlSegValue1("17105");
//        result.setGLJrnDtlSegValue2("0000");
//        result.setGLJrnDtlSegValue3("000000000");
//        result.setGLJrnDtlSegValue4("");
//        result.setGLJrnDtlSegValue5("");
//        result.setGLJrnDtlSegValue6("");
//        result.setCheckHedDocPaymentTotal(BigDecimal.valueOf(2550.000));
//        result.setCheckHedCurrencyCode("USD");
//        result.setVendor1Name("Etisalat");
//        result.setVendor1VendorID("VN0445");
//        result.setGLJrnDtlSourceModule("AP");
//        when(glDataClient.exportGLData(eq(year), eq(period), eq(isHKD))).thenReturn(Arrays.asList(result));
//
//        String actualResult = getFirstLine(glDataService.exportGlData(year, period, isHKD));
//        String expectedResult = "BTN_AP    14012021             99999999    17105-0000HKD 1984971         11984971         1      AP Paym: 50000001 Etisalat    CCUSCD:VN0445, VOUNO:PY00000025, CCTID:, REGCO:010-00000, CURCD:HKD, CURAMT:2550.00, PRDCD:0000                                                        010-000001               1     0000        0 ";
//        assertEquals(expectedResult, actualResult);
    }

    @Test
    void exportGlDataCashReceipt() throws ParseException {
//        final Integer year = 2021;
//        final Integer period = 12;
//        final Boolean isHKD = true;
//        ExportGLDataResult result = new ExportGLDataResult();
//        result.setGLJrnDtlBookCreditAmount(BigDecimal.valueOf(372777));
//        result.setGLJrnDtlBookDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlCompany("010");
//        result.setGLJrnDtlCreditAmount(BigDecimal.valueOf(372777));
//        result.setGLJrnDtlCurrencyCode("HKD");
//        result.setGLJrnDtlDebitAmount(BigDecimal.valueOf(0));
//        result.setGLJrnDtlDescription("AR CR: SET002 BT Hong Kong Ltd");
//        result.setGLJrnDtlFiscalPeriod(period);
//        result.setGLJrnDtlFiscalYear(year);
//        result.setGLJrnDtlLegalNumber("ACR00000027");
//        result.setGLJrnDtlJournalCode("CR");
//        result.setGLJrnDtlJournalLine(2);
//        result.setGLJrnDtlJournalNum(13);
//        result.setGLJrnDtlARInvoiceNum(100813);
//        result.setGLJrnDtlCheckNum(0);
//        result.setGLJrnDtlCRHeadNum(0);
//        result.setGLJrnDtlJEDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-20"));
//        result.setGLJrnDtlPosted(true);
//        result.setGLJrnDtlPostedDate(new SimpleDateFormat("yyyy-mm-DD").parse("2021-12-20"));
//        result.setGLJrnDtlSegValue1("15203");
//        result.setGLJrnDtlSegValue2("0000");
//        result.setGLJrnDtlSegValue3("000000000");
//        result.setGLJrnDtlSegValue4("");
//        result.setGLJrnDtlSegValue5("");
//        result.setGLJrnDtlSegValue6("");
//        result.setCashHeadCurrencyCode("HKD");
//        result.setCashHeadDocTranAmt(BigDecimal.valueOf(500000.00));
//        result.setCustomer1CustID("D000039");
//        result.setCustomer1Name("BT Hong Kong Ltd");
//        result.setGLJrnDtlSourceModule("AR");
//        when(glDataClient.exportGLData(eq(year), eq(period), eq(isHKD))).thenReturn(Arrays.asList(result));
//
//        String actualResult = getFirstLine(glDataService.exportGlData(year, period, isHKD));
//        System.out.println(actualResult);
//        String expectedResult = "BTN_AR    20012021             99999999    15203-0000HKD 37277700        137277700        1      AR CR: SET002 BT Hong Kong LtdCCUSCD:D000039, VOUNO:, CCTID:, REGCO:010-00000, CURCD:HKD, CURAMT:500000.00, PRDCD:0000                                                               010-0000013              2     0000        0 ";
//        assertEquals(expectedResult, actualResult);
    }
}