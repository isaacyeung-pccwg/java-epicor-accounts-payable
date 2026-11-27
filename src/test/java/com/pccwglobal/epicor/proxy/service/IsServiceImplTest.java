package com.pccwglobal.epicor.proxy.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.IsSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.exception.ApException;
import com.pccwglobal.epicor.proxy.jdbc.mapper.CostItemMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.InvoiceSettlementMapper;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetLegalNumberOptsResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceHeader;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumDsOut;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumGenOpts;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumParameters;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListValue;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoInvcCreditRpt;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrder;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderCreateIs;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderIs;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsApinpcdt;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsApinpchg;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsInvoice;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;

@ExtendWith(MockitoExtension.class)
class IsServiceImplTest {

	@Mock
	InvoiceSettlementMapper isMapper;

	@Mock
	CostItemMapper ciMapper;

	@Mock
	IsSvcClient isSvcClient;

	@Mock
	VendorSvcClient vendorSvcClient;

	@Mock
	APInvGrpSvcClient aPInvGrpSvcClient;

	@Mock
	APInvGroupService aPInvGroupService;

	@InjectMocks
    IsServiceImpl isService;

	@Test
    void batchHandshake() {
		isService.batchHandshake();
	}

	@Test
    void handshake() {
		try {
			String isid = "123456";
			List<InsightIsApinpchg> list = new ArrayList<InsightIsApinpchg>();
			InsightIsApinpchg chg = new InsightIsApinpchg();
			chg.setIdentifier("identifier");
			chg.setTermsCode("termsCode");
			chg.setTrxType(new Integer(4091));
			chg.setNetOriginalAmt(new BigDecimal(0));
			chg.setCompanyCode("010");
			chg.setTrxCtrlNum("trxCtrlNum");
			list.add(chg);
			Mockito.when(isMapper.getIsApinpchg(eq(isid))).thenReturn(list);
			EpicorAPInvoiceHeader response = new EpicorAPInvoiceHeader();
			response.setDebitMemo(new Boolean(false));
			Mockito.when(isSvcClient.createAPInvoiceHeader(eq(chg.getCompanyCode()), any(EpicorAPInvoiceHeader.class))).thenReturn(response);
			EpicorAPInvoiceGetLegalNumberOptsResponse optsResponse = new EpicorAPInvoiceGetLegalNumberOptsResponse();
			optsResponse.setParameters(new EpicorLegalNumParameters());
			optsResponse.getParameters().setDs(new EpicorLegalNumDsOut());
			optsResponse.getParameters().getDs().setLegalNumGenOpts(new ArrayList<EpicorLegalNumGenOpts>());
			EpicorLegalNumGenOpts opt = new EpicorLegalNumGenOpts();
			optsResponse.getParameters().getDs().getLegalNumGenOpts().add(opt);
			Mockito.when(isSvcClient.getLegalNumberOpts(eq(chg.getCompanyCode()), any(EpicorLegalNumRequest.class))).thenReturn(optsResponse);
			EpicorLegalNumResponse lnResponse = new EpicorLegalNumResponse();
			lnResponse.setParameters(new EpicorLegalNumParameters());
			lnResponse.getParameters().setDs(new EpicorLegalNumDsOut());
			lnResponse.getParameters().getDs().setAPInvHed(new ArrayList<EpicorAPInvoiceHeader>());
			EpicorAPInvoiceHeader header = new EpicorAPInvoiceHeader();
			lnResponse.getParameters().getDs().getAPInvHed().add(header);
			Mockito.when(isSvcClient.assignLegalNumber(eq(chg.getCompanyCode()), any(EpicorLegalNumRequest.class))).thenReturn(lnResponse);
			List<InsightIsApinpcdt> detailList = new ArrayList<InsightIsApinpcdt>();
			InsightIsApinpcdt cdt = new InsightIsApinpcdt();
			cdt.setTrxCtrlNum("trxCtrlNum");
			cdt.setAmtTax(new BigDecimal(1));
			detailList.add(cdt);
			Mockito.when(isMapper.getIsApinpcdt(eq(chg.getIdentifier()))).thenReturn(detailList);
			isService.handshake(isid);
		}
		catch (ApException e) {
		}
	}

	@Test
    void delete() {
		String companyId = "010";
		String invoiceNum = "IS00123456-1";
		String vendorCode = "VN0202";
		String reason = "NA";
		List<EpicorVendor> vendors = new ArrayList<EpicorVendor>();
		EpicorVendor ev = new EpicorVendor();
		ev.setVendorNum(new Integer(1234));
		ev.setTermsCode("termsCode");
		vendors.add(ev);
		Mockito.when(vendorSvcClient.listByVendorId(eq(companyId), eq(vendorCode))).thenReturn(vendors);
		isService.delete(companyId, invoiceNum, vendorCode, reason);
	}

	@Test
    void unlockGroup() {
        String company = "010";
        String groupid = "IS230706";
		isService.unlockGroup(company, groupid);
	}

	@Test
	void apInvGrpSvcList() {
        String company = "010";
        APInvGrpSvcListResponse res = new APInvGrpSvcListResponse();
        res.setValue(new ArrayList<APInvGrpSvcListValue>());
        APInvGrpSvcListValue v = new APInvGrpSvcListValue();
        v.setCompany(company);
        v.setGroupID("staging");
        res.getValue().add(v);
        Mockito.when(aPInvGrpSvcClient.apInvGrpSvcList(eq(company))).thenReturn(res);
        isService.apInvGrpSvcList(company);
	}

	@Test
	void apInvGrpSvcList2() {
        String company = "010";
        APInvGrpSvcListResponse res = new APInvGrpSvcListResponse();
        Mockito.when(aPInvGrpSvcClient.apInvGrpSvcList(eq(company))).thenReturn(res);
        isService.apInvGrpSvcList(company);
	}

	@Test
	void apInvGrpSvcList3() {
        String company = "010";
        isService.apInvGrpSvcList(company);
	}

	@Test
	void createIS() {
		String serviceOrder = "InterCom";
		Integer rid = 123456;
		String orderType = "";
		Integer company = 1;
		String compName = "My company";
		Integer srcCompany = 3;
		Integer targetCompany = 5;
		String currency = "HKD";
		String vendorCode = "VN2020";
		String taxCode = "9GST";
		Integer cisid = 2;
		Integer soid = 4;
		BigDecimal unitCost = new BigDecimal(0);
		BigDecimal remainingQty = new BigDecimal("0.5");
		Integer cid = 654321;
		Integer isid = 456789;
		InsightPcCostItem costItem = new InsightPcCostItem ();
		costItem.setId(cid);
		costItem.setSignedCo(company);
		costItem.setUnitCost(unitCost);
		costItem.setVendorCode(vendorCode);
		costItem.setCurrency(currency);
		List<InsightInterCoServOrder> soList = new ArrayList<InsightInterCoServOrder>();
		InsightInterCoServOrder so = new InsightInterCoServOrder();
		so.setNewReqId(rid);
		soList.add(so);
		Mockito.when(isMapper.getReadyList()).thenReturn(soList);
		List<InsightPcReceipts> rList = new ArrayList<InsightPcReceipts>();
		InsightPcReceipts r = new InsightPcReceipts();
		rList.add(r);
		Mockito.when(ciMapper.getReceiptsByReqID(eq(rid))).thenReturn(rList);
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setReceiveQty(new BigDecimal(1));
		cis.setReceiptId(rid);
		cis.setInterCoServOrderType(orderType);
		cis.setSignedCo(company);
		cis.setSourceSignedCo(srcCompany);
		cis.setTargetSignedCo(targetCompany);
		cis.setCurrency(currency);
		cis.setVendorCode(vendorCode);
		cis.setId(cisid);
		cis.setInterCoServOrderId(soid);
		cis.setUnitCost(unitCost);
		cisList.add(cis);
		Mockito.when(isMapper.getProcessList()).thenReturn(cisList);
		Mockito.when(isMapper.getRemainingQuantity(eq(rid))).thenReturn(remainingQty);
		Mockito.when(isMapper.getInsightPcCostItem(eq(rid))).thenReturn(costItem);
		Mockito.when(isMapper.getCompanyName(eq(company))).thenReturn(compName);
		InsightIsInvoice inv = new InsightIsInvoice();
		Mockito.when(isMapper.getInsightIsInvoice(any())).thenReturn(inv);
		isService.createIS(serviceOrder, null);
	}

	@Test
	void createIS2() {
		isService.createIS("", null);;
	}

	@Test
	void processCreateIS() {
//		Mockito.when(isMapper.getInterCoServOrderTaxCode(eq(srcCompany), eq(targetCompany), eq(orderType), "AP")).return(taxCode);
		isService.processCreateIS("", null);
	}

	@Test
	void processCreateIS2() {
		String serviceOrder = "InterCom";
		Integer rid = 123456;
		String orderType = "";
		Integer company = 1;
		Integer srcCompany = 3;
		Integer targetCompany = 5;
		String currency = "HKD";
		String vendorCode = "VN2020";
		Integer cisid = 2;
		Integer soid = 4;
		String maxInvLine = "abc";
		Date d = new Date();
		Mockito.when(isMapper.getGenericCodeDescription(eq("SysDefault"), eq("MAX_INV_LINE"))).thenReturn(maxInvLine);
//		BigDecimal remainingQty = new BigDecimal("0");
//		Mockito.when(isMapper.getRemainingQuantity(eq(rid))).thenReturn(remainingQty);
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setReceiveQty(new BigDecimal(0));
		cis.setReceiptId(rid);
		cis.setInterCoServOrderType(orderType);
		cis.setSignedCo(company);
		cis.setSourceSignedCo(srcCompany);
		cis.setTargetSignedCo(targetCompany);
		cis.setCurrency(currency);
		cis.setVendorCode(vendorCode);
		cis.setId(cisid);
		cis.setInterCoServOrderId(soid);
		cis.setUnitCost(new BigDecimal(0));
		cisList.add(cis);
		Mockito.when(isMapper.getProcessListWithDate(eq(d))).thenReturn(cisList);
		isService.processCreateIS(serviceOrder, d);
	}

	@Test
	void processCreateIS3() {
		String serviceOrder = "InterCom";
		String maxInvLine = "10";
		Mockito.when(isMapper.getGenericCodeDescription(eq("SysDefault"), eq("MAX_INV_LINE"))).thenReturn(maxInvLine);
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setReceiveQty(new BigDecimal(0));
		cisList.add(cis);
		Mockito.when(isMapper.getProcessList()).thenReturn(cisList);
		isService.processCreateIS(serviceOrder, null);
	}

	@Test
	void processCreateIS4() {
		String serviceOrder = "InterCom";
		Mockito.when(isMapper.getProcessList()).thenReturn(null);
		isService.processCreateIS(serviceOrder, null);
	}

	@Test
	void processCreateIS5() {
		String serviceOrder = "InterCom";
		Integer rid = 123456;
		String orderType = "";
		Integer company = 1;
		Integer srcCompany = 3;
		Integer targetCompany = 5;
		String currency = "HKD";
		String vendorCode = "VN2020";
		Integer cisid = 2;
		Integer soid = 4;
		String maxInvLine = "abc";
		Date d = new Date();
		Mockito.when(isMapper.getGenericCodeDescription(eq("SysDefault"), eq("MAX_INV_LINE"))).thenReturn(maxInvLine);
		BigDecimal remainingQty = new BigDecimal("-1");
		Mockito.when(isMapper.getRemainingQuantity(eq(rid))).thenReturn(remainingQty);
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setReceiveQty(new BigDecimal(0.5));
		cis.setReceiptId(rid);
		cis.setInterCoServOrderType(orderType);
		cis.setSignedCo(company);
		cis.setSourceSignedCo(srcCompany);
		cis.setTargetSignedCo(targetCompany);
		cis.setCurrency(currency);
		cis.setVendorCode(vendorCode);
		cis.setId(cisid);
		cis.setInterCoServOrderId(soid);
		cis.setUnitCost(new BigDecimal(0));
		cisList.add(cis);
		Mockito.when(isMapper.getProcessListWithDate(eq(d))).thenReturn(cisList);
		isService.processCreateIS(serviceOrder, d);
	}

	@Test
	void createV2IS() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		String rptType = "INVC";
		BigDecimal charge = new BigDecimal(1);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setMonth(month);
		icr.setInterCoServOrderId(2);
		icr.setNewReqId(newReqId);
		icr.setRptType(rptType);
		icr.setCharge(new BigDecimal(1));
		icr.setPaidType("M");
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		List<InsightPcReceipts> rList = new ArrayList<InsightPcReceipts>();
		InsightPcReceipts r = new InsightPcReceipts();
		r.setUnitCost(charge);
		r.setItemCode("MRC");
		rList.add(r);
		Mockito.when(ciMapper.getReceiptsV2ByReqID(eq(newReqId), eq(year * 12 + month))).thenReturn(rList);
		String orderType = "ServCo-To-TechCo";
		Integer company = 1;
		String currency = "HKD";
		String vendorCode = "VN2020";
		String dtlDesc = "Recurring Service Charge - Monthly";
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setInterCoServOrderType(orderType);
		cis.setSignedCo(company);
		cis.setCurrency(currency);
		cis.setVendorCode(vendorCode);
		cis.setRptType(rptType);
		cis.setInvcDtlCharge(charge);
		cis.setInvcDtlDescription(dtlDesc);
		cisList.add(cis);
		Mockito.when(isMapper.getProcessV2List(any(String.class))).thenReturn(cisList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2IS2() {
		isService.createV2IS("");
	}

	@Test
	void createV2IS3() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setYear(year);
		icr.setMonth(month);
		icr.setInterCoServOrderId(2);
		icr.setNewReqId(newReqId);
		icr.setRptType("INVC");
		icr.setCharge(new BigDecimal(1));
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2IS4() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setMonth(month);
		icr.setInterCoServOrderId(2);
		icr.setNewReqId(newReqId);
		icr.setRptType("INVC");
		icr.setCharge(new BigDecimal(1));
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2IS5() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setInterCoServOrderId(2);
		icr.setNewReqId(newReqId);
		icr.setRptType("INVC");
		icr.setCharge(new BigDecimal(1));
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2IS6() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setMonth(month);
		icr.setNewReqId(newReqId);
		icr.setRptType("INVC");
		icr.setCharge(new BigDecimal(1));
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2IS7() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setMonth(month);
		icr.setInterCoServOrderId(2);
		icr.setRptType("INVC");
		icr.setCharge(new BigDecimal(1));
		icrList.add(icr);
		Mockito.when(isMapper.getMappingList()).thenReturn(icrList);
		isService.createV2IS(serviceOrder);
	}

	@Test
	void createV2CreditNote() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		String rptType = "CN";
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setMonth(month);
		icr.setCnLegalNo("No");
		icr.setNewReqId(newReqId);
		icr.setRptType(rptType);
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		List<InsightPcReceipts> rList = new ArrayList<InsightPcReceipts>();
		InsightPcReceipts r = new InsightPcReceipts();
		rList.add(r);
		Mockito.when(ciMapper.getReceiptsV2ByReqID(eq(newReqId), eq(year * 12 + month))).thenReturn(rList);
		String orderType = "ServCo-To-TechCo";
		Integer company = 1;
		String currency = "HKD";
		String vendorCode = "VN2020";
		BigDecimal charge = new BigDecimal(1);
		BigDecimal unitCost = new BigDecimal(1);
		String dtlDesc = "Recurring Service Charge - Monthly";
		List<InsightInterCoServOrderCreateIs> cisList = new ArrayList<InsightInterCoServOrderCreateIs>();
		InsightInterCoServOrderCreateIs cis = new InsightInterCoServOrderCreateIs();
		cis.setInterCoServOrderType(orderType);
		cis.setSignedCo(company);
		cis.setCurrency(currency);
		cis.setVendorCode(vendorCode);
		cis.setRptType(rptType);
		cis.setInvcDtlCharge(charge);
		cis.setUnitCost(unitCost);
		cis.setInvcDtlDescription(dtlDesc);
		cisList.add(cis);
		Mockito.when(isMapper.getProcessV2CreditNoteList(any(String.class))).thenReturn(cisList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void createV2CreditNote2() {
		isService.createV2CreditNote("");
	}

	@Test
	void createV2CreditNote3() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setYear(year);
		icr.setMonth(month);
		icr.setCnLegalNo("No");
		icr.setNewReqId(newReqId);
		icr.setRptType("CN");
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void createV2CreditNote4() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setMonth(month);
		icr.setNewReqId(newReqId);
		icr.setRptType("CN");
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void createV2CreditNote5() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setMonth(month);
		icr.setCnLegalNo("No");
		icr.setNewReqId(newReqId);
		icr.setRptType("CN");
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void createV2CreditNote6() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer newReqId = new Integer(3);
		Integer year = new Integer(2024);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setCnLegalNo("No");
		icr.setNewReqId(newReqId);
		icr.setRptType("CN");
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void createV2CreditNote7() {
		String serviceOrder = "InterCom";
		List<InsightInterCoInvcCreditRpt> icrList = new ArrayList<InsightInterCoInvcCreditRpt>();
		Integer year = new Integer(2024);
		Integer month = new Integer(10);
		InsightInterCoInvcCreditRpt icr = new InsightInterCoInvcCreditRpt();
		icr.setSalesId(1);
		icr.setYear(year);
		icr.setCnLegalNo("No");
		icr.setMonth(month);
		icr.setRptType("CN");
		icrList.add(icr);
		Mockito.when(isMapper.getCNMappingList()).thenReturn(icrList);
		isService.createV2CreditNote(serviceOrder);
	}

	@Test
	void retrieveServOrderIsList() {
		Integer isid = new Integer(1);
		List<InsightInterCoInvcCreditRpt> rptList = new ArrayList<InsightInterCoInvcCreditRpt>();
		InsightInterCoInvcCreditRpt rpt = new InsightInterCoInvcCreditRpt();
		rptList.add(rpt);
		Mockito.when(isMapper.getInvcCreditRptIsList()).thenReturn(rptList);
		List<InsightInterCoServOrderIs> soiList = new ArrayList<InsightInterCoServOrderIs>();
		InsightInterCoServOrderIs soi = new InsightInterCoServOrderIs();
		soi.setInvoiceId(isid);
		soiList.add(soi);
		Mockito.when(isMapper.getInterCoServOrderIsList(null)).thenReturn(soiList);
		InsightIsInvoice invoice = new InsightIsInvoice ();
		invoice.setInvoiceAmount(new BigDecimal(0));
		Mockito.when(isMapper.getInsightIsInvoice(eq(isid))).thenReturn(invoice);
		isService.retrieveServOrderIsList();
	}

}
