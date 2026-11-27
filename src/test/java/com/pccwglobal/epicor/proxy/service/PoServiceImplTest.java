package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.PoSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.jdbc.mapper.CompanyMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.EpicorPrPoMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.LocationMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.PurchaseRequestMapper;
import com.pccwglobal.epicor.proxy.pubsub.PubsubOutboundGateway;
import com.pccwglobal.epicor.proxy.util.PartNumUtil;
import com.pccwglobal.epicor.proxy.util.RefNumUtil;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PORel;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoHeader;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestDetail;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestHeader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PoServiceImplTest {

    @Mock
    PurchaseRequestMapper purchaseRequestMapper;
    @Mock
    PoSvcClient poSvcClient;
    @Mock
    RefNumUtil refNumUtil;
    @Mock
    PartNumUtil partNumUtil;
    @Mock
    VendorSvcClient vendorSvcClient;
    @Mock
    CompanyMapper companyMapper;
    @Mock
    EpicorPrPoMapper epicorPrPoMapper;
    @Mock
    CompanySvcClient companySvcClient;
    @Mock
    LocationMapper locationMapper;
    @Mock
    PubsubOutboundGateway pubsubOutboundGateway;

    @InjectMocks
    PoServiceImpl poService = new PoServiceImpl();

    @Test
    void fetchByPoNum() {
        String company = "010";
        String poNum = "PO123456";
        Integer poId = 123456;
        when(poSvcClient.getById(eq(company), eq(poId))).thenReturn(new PoHeader());
        PoHeader poHeader = poService.fetchByPoNum(company, poNum);
        assertNotNull(poHeader);
        verify(poSvcClient).getById(eq(company), eq(poId));
    }

    @Test
    void fetchDetailsByPoNum() {
        String company = "010";
        String poNum = "PO123456";
        Integer poId = 123456;
        when(poSvcClient.getDetailsById(eq(company), eq(poId))).thenReturn(Arrays.asList(new PoDetail()));
        List<PoDetail> details = poService.fetchDetailsByPoNum(company, poNum);
        assertNotNull(details);
        assertEquals(1, details.size());
        verify(poSvcClient).getDetailsById(eq(company), eq(poId));
    }

    @Test
    void createPoSuccess() {
        String company = "010";
        Integer prId = 1;
        String user = "user";
        String poNum = "PO123456";
        String fullPoNum = "PO000123456";
        Integer poId = 123456;
        Integer signedCo = 3;
        String vendorCode = "VN1234";
        String location = "TT1";
        Integer locationId = 1;

        InsightPurchaseRequestHeader header = new InsightPurchaseRequestHeader();
        header.setId(prId);
        header.setCurrentStep(4);
        header.setSignedCo(signedCo);
        header.setVendorCode(vendorCode);
        header.setShipToLoc(location);
        when(purchaseRequestMapper.getHeader(eq(prId))).thenReturn(header);
        when(companyMapper.getEpicorCompany(eq(signedCo))).thenReturn(company);

        EpicorCompany epicorCompany = new EpicorCompany();
        epicorCompany.setCompany(company);
        epicorCompany.setName("Company 1");
        when(companySvcClient.findCompany(eq(company))).thenReturn(epicorCompany);

        EpicorVendor epicorVendor = new EpicorVendor();
        epicorVendor.setVendorNum(123);
        when(vendorSvcClient.listByVendorId(eq(company), eq(vendorCode))).thenReturn(Arrays.asList(epicorVendor));

        when(locationMapper.getIdByLocation(eq(location))).thenReturn(locationId);

        InsightPurchaseRequestDetail detail = new InsightPurchaseRequestDetail();
        detail.setLineNum(1);

        PoHeader poHeader = new PoHeader();
        poHeader.setPoNum(poId);
        when(poSvcClient.createPo(eq(company), any(PoRequest.class))).thenReturn(poHeader);
        when(purchaseRequestMapper.getDetails(eq(prId))).thenReturn(Arrays.asList(detail));
        when(poSvcClient.getPORel(eq(company), eq(poId), eq(1), eq(1))).thenReturn(new PORel());
        when(refNumUtil.getPONum(eq(poId))).thenReturn(fullPoNum);

        poService.createPo(prId, user);

        verify(poSvcClient).createPo(eq(company), any(PoRequest.class));
        verify(poSvcClient).patchPORel(eq(company), eq(poId), eq(1), eq(1), any(PORel.class));
        verify(purchaseRequestMapper).updatePONumById(eq(fullPoNum), eq(prId));
        verify(purchaseRequestMapper).insertEventLog(eq(prId), eq(user), any(String.class));
        verify(epicorPrPoMapper).updateByPrId(eq(fullPoNum), eq(true), any(String.class), eq(prId));
    }
}