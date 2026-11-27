package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.converter.EcVoucherConverter;
import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.EcSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.jdbc.mapper.InsightECVoucherMapper;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.*;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightECVoucherHeader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EcServiceImplTest {

    private static final Logger logger = LoggerFactory.getLogger(EcServiceImplTest.class);

    @Mock
    private InsightECVoucherMapper insightECVoucherMapper;
    @Mock
    private EcVoucherConverter ecVoucherConverter;
    @Mock
    private VendorSvcClient vendorSvcClient;
    @Mock
    private EcSvcClient ecSvcClient;
    @Mock
    private APInvGroupService apInvGroupService;
    @Mock
    private PubsubOutboundGateway pubsubOutboundGateway;
    @Mock
    private APInvGrpSvcClient apInvGrpSvcClient;
    @Mock
    private CompanySvcClient companySvcClient;

    @InjectMocks
    private EcServiceImpl ecService = new EcServiceImpl();

    @Test
    void generateVoucherHeaderNotFound() {
        final String ecRefNum = "EC123456";

        InsightECVoucherHeader header = new InsightECVoucherHeader();
        header.setIsHandshaked(true);

        Mockito.when(insightECVoucherMapper.findByEcRefNo(ecRefNum)).thenReturn(null);

        Boolean result = ecService.generateVoucher(ecRefNum);
        assertFalse(result, "should return true");
    }

    @Test
    void generateVoucherHandshakedAlready() {
        final String ecRefNum = "EC123456";

        InsightECVoucherHeader header = new InsightECVoucherHeader();
        header.setIsHandshaked(true);

        Mockito.when(insightECVoucherMapper.findByEcRefNo(ecRefNum)).thenReturn(header);

        Boolean result = ecService.generateVoucher(ecRefNum);
        assertTrue(result, "should return true");
    }

    @Test
    void generateVoucherNoDetails() {
        final String ecRefNum = "EC123456";
        final Integer headerId = 1;

        InsightECVoucherHeader header = new InsightECVoucherHeader();
        header.setIsHandshaked(false);
        header.setId(headerId);

        Mockito.when(insightECVoucherMapper.findByEcRefNo(ecRefNum)).thenReturn(header);
        Mockito.when(insightECVoucherMapper.findByHeaderId(headerId)).thenReturn(Collections.emptyList());

        Boolean result = ecService.generateVoucher(ecRefNum);
        assertFalse(result, "should return true");
    }

    @Test
    void generateVoucherHeaderEpicorCompanyNotExist() {
        final String ecRefNum = "EC123456";
        final Integer headerId = 1;
        final String company = "010";

        InsightECVoucherHeader header = new InsightECVoucherHeader();
        header.setIsHandshaked(false);
        header.setCompany(company);
        header.setId(headerId);

        InsightECVoucherDetail detail = new InsightECVoucherDetail();
        List<InsightECVoucherDetail> details = Arrays.asList(detail);

        Mockito.when(insightECVoucherMapper.findByEcRefNo(ecRefNum)).thenReturn(header);
        Mockito.when(insightECVoucherMapper.findByHeaderId(headerId)).thenReturn(details);
        Mockito.when(companySvcClient.findCompany(company)).thenThrow(new NotFoundException());

        Boolean result = ecService.generateVoucher(ecRefNum);
        assertFalse(result, "should return false");
    }

    @Test
    void generateVoucherSuccess() {
        final String ecRefNum = "EC123456";
        final Integer headerId = 1;
        final String company = "010";
        final String vendorCode = "VN1234";
        final Integer vendorNum = 1;
        final String groupId = "staging";
        final String legalNumber = "PVO1234";
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyMMdd");
        LocalDateTime now = LocalDateTime.now();
        final String targetGroupId = "EC" + dtf.format(now);

        InsightECVoucherHeader header = new InsightECVoucherHeader();
        header.setIsHandshaked(false);
        header.setCompany(company);
        header.setId(headerId);
        header.setVendorCode(vendorCode);

        InsightECVoucherDetail detail = new InsightECVoucherDetail();
        List<InsightECVoucherDetail> details = Arrays.asList(detail);

        Mockito.when(insightECVoucherMapper.findByEcRefNo(ecRefNum)).thenReturn(header);
        Mockito.when(insightECVoucherMapper.findByHeaderId(headerId)).thenReturn(details);

        EpicorCompany epicorCompany = new EpicorCompany();
        epicorCompany.setCompany(company);

        Mockito.when(companySvcClient.findCompany(company)).thenReturn(epicorCompany);

        EpicorVendor vendor = new EpicorVendor();
        vendor.setVendorNum(vendorNum);
        List<EpicorVendor> vendors = Arrays.asList(vendor);
        Mockito.when(vendorSvcClient.listByVendorId(company, vendorCode)).thenReturn(vendors);

        EpicorECAPInvoice epicorECAPInvoice = new EpicorECAPInvoice();
        epicorECAPInvoice.setCompany(company);
        Mockito.when(ecVoucherConverter.insightEcVoucherHeaderToEpicorApInvoice(header, vendorNum, groupId)).thenReturn(epicorECAPInvoice);
        EpicorECAPInvoiceDetail epicorECAPInvoiceDetail = new EpicorECAPInvoiceDetail();
        Mockito.when(ecVoucherConverter.insightEcVoucherDetailToEpicorApInvoiceDetail(header, detail, vendorNum)).thenReturn(epicorECAPInvoiceDetail);
        EpicorECAPInvoice createdApInvoice = new EpicorECAPInvoice();
        Mockito.when(ecSvcClient.getAPInvoiceHeader(header.getCompany(), vendorNum, ecRefNum)).thenReturn(createdApInvoice);

        List<APInvExpTGLC> newAPInvExpTGLCs = new ArrayList<>();

        APInvoiceTableset apInvoiceTableset = new APInvoiceTableset();
        apInvoiceTableset.setApInvExpTGLCs(newAPInvExpTGLCs);
        apInvoiceTableset.setApInvExp(new ArrayList<>());
        apInvoiceTableset.setApInvExpTGLCs(new ArrayList<>());

        Mockito.when(ecSvcClient.getAPInvoiceTableset(eq(epicorECAPInvoice.getCompany()), eq(vendorNum), eq(ecRefNum))).thenReturn(apInvoiceTableset);

        APInvHed apInvHed = new APInvHed();
        apInvHed.setCompany(company);
        apInvHed.setInvoiceNum(ecRefNum);
        apInvHed.setVendorNum(vendorNum);
        apInvHed.setLegalNumber(legalNumber);
        Mockito.when(ecSvcClient.getAPInvHed(eq(epicorECAPInvoice.getCompany()), eq(vendorNum), eq(ecRefNum))).thenReturn(apInvHed);

        List<APInvHed> apInvHeds = Arrays.asList(apInvHed);
        Mockito.when(ecSvcClient.getListByGroupIDAndInvoiceNum(eq(company), eq(groupId), eq(ecRefNum))).thenReturn(apInvHeds);

        APInvHedTransfer apInvHedTransfer = new APInvHedTransfer();
        apInvHedTransfer.setInvoiceNum(ecRefNum);
        apInvHedTransfer.setVendorNum(vendorNum);
        List<APInvHedTransfer> apInvHedTransfers = Arrays.asList(apInvHedTransfer);
        APInvHedListTableset apInvHedListTableset = APInvHedListTableset.builder().build();
        apInvHedListTableset.setApInvHedList(apInvHeds);
        apInvHedListTableset.setApInvHedTransferList(apInvHedTransfers);

        Mockito.when(ecSvcClient.getAPInvHedTransferList(eq(company), Mockito.any(), eq(groupId))).thenReturn(apInvHedListTableset);

        Boolean result = ecService.generateVoucher(ecRefNum);
        assertTrue(result, "should return true");

        verify(apInvGroupService).createIfNotExist(eq(company), eq(groupId));
        verify(apInvGroupService).createIfNotExist(eq(company), eq(targetGroupId));
        verify(ecSvcClient).createApInvoice(any(EpicorECAPInvoice.class));
        verify(ecSvcClient).transferApInvoices(eq(company), any(APInvHedListTableset.class), eq(groupId), eq(targetGroupId));
        verify(apInvGrpSvcClient).unlockAPInvGrp(eq(company), eq(targetGroupId));
        verify(insightECVoucherMapper).markAsHandshaked(eq(legalNumber), eq(ecRefNum));
    }
}