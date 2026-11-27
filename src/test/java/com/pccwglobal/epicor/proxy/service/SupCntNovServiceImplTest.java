package com.pccwglobal.epicor.proxy.service;

import static org.mockito.ArgumentMatchers.eq;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pccwglobal.epicor.proxy.jdbc.mapper.CostItemMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.PurchaseRequestMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.SupCntNovMapper;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcSupCntNov;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqDetail;
import com.pccwglobal.epicor.proxy.vo.insight.PCReqHeader;

@ExtendWith(MockitoExtension.class)
class SupCntNovServiceImplTest {

	@Mock
	SupCntNovMapper scnMapper;

	@Mock
	CostItemMapper ciMapper;

	@Mock
	PurchaseRequestMapper prMapper;

	@Mock
	PoService poService;

	@Mock
	PrService prService;

	@InjectMocks
	SupCntNovServiceImpl scnService;

	@Test
	void process() {
		String identifier = "abc";
		Date now = new Date();
		Integer occupyFlag = new Integer(0);
		Integer cid = new Integer(1);
		Integer did = new Integer(2);
		Integer hid = new Integer(3);
		Integer signedCo = new Integer(4);
		Integer scnid = new Integer(5);
		String itemCode = "MRC";
		BigDecimal qty = new BigDecimal("0.9");
		BigDecimal newQty = new BigDecimal("0.5");
		BigDecimal q = new BigDecimal("0.25");
		BigDecimal mQty = new BigDecimal("0.1");
		String vendorCode = "VN0202";
		String ccc = "CS61";
		String itemStatus = "Active";
		List<InsightPcSupCntNov> scnList = new ArrayList<InsightPcSupCntNov>();
		InsightPcSupCntNov scn = new InsightPcSupCntNov();
		InsightCostItem ci = new InsightCostItem();
		ci.setReqDetailId(did);
		ci.setStartDate(now);
		ci.setEndDate(now);
		ci.setItemCode(itemCode);
		ci.setVendorCode(vendorCode);
		ci.setItemStatus(itemStatus);
		ci.setQuantity(qty);
		ci.setOccupyFlag(occupyFlag);
		scn.setId(scnid);
		scn.setCostItemId(cid);
		scn.setCi(ci);
		scn.setEffectiveDate(now);
		scn.setVendorCode(vendorCode);
		scn.setNewSignedCo(signedCo);
		scn.setNewCcc(ccc);
		scn.setNewCostItemQty(newQty);
		scnList.add(scn);
		PCReqDetail d = new PCReqDetail();
		d.setReqId(hid);
		PCReqHeader h = new PCReqHeader();
//		Mockito.when(scnMapper.getUnprocessed(eq(identifier))).thenReturn(scnList);
//		Mockito.when(ciMapper.getCostItemById(eq(cid))).thenReturn(ci);
//		Mockito.when(scnMapper.getPCReqDetail(eq(did))).thenReturn(d);
//		Mockito.when(ciMapper.getCostItemMatchedQty(eq(cid))).thenReturn(mQty);
//		Mockito.when(scnMapper.getPCReqHeader(eq(hid))).thenReturn(h);
		Calendar c = Calendar.getInstance();
		c.setTime(scn.getEffectiveDate());
		c.add(Calendar.DATE, -1);
//		Mockito.when(scnMapper.getRecevingQtyBeforeCurrentPeriod(eq(cid), eq(c.getTime()))).thenReturn(q);
//		scnService.process(identifier);
	}
/*
	@Test
	void novationReady() {
		Date now = new Date();
		Integer cid = new Integer(1);
		Integer scnid = new Integer(5);
		String itemStatus = "Active";
		String itemCode = "MRC";
		BigDecimal qty = new BigDecimal("0.9");
		BigDecimal newQty = new BigDecimal("0.5");
		BigDecimal q = new BigDecimal("0.25");
		BigDecimal mQty = new BigDecimal("0.1");
		List<InsightPcSupCntNov> scnList = new ArrayList<InsightPcSupCntNov>();
		InsightPcSupCntNov scn = new InsightPcSupCntNov();
		InsightCostItem ci = new InsightCostItem();
		ci.setItemStatus(itemStatus);
		ci.setItemCode(itemCode);
		ci.setStartDate(now);
		ci.setEndDate(now);
		ci.setQuantity(qty);
		scn.setId(scnid);
		scn.setCi(ci);
		scn.setCostItemId(cid);
		scn.setEffectiveDate(now);
		scn.setNewCostItemQty(newQty);
		scnList.add(scn);
		Mockito.when(scnMapper.getNovationReady()).thenReturn(scnList);
		Mockito.when(ciMapper.getCostItemById(eq(cid))).thenReturn(ci);
		Mockito.when(ciMapper.getCostItemMatchedQty(eq(cid))).thenReturn(mQty);
		Calendar c = Calendar.getInstance();
		c.setTime(scn.getEffectiveDate());
		c.add(Calendar.DATE, -1);
		Mockito.when(scnMapper.getRecevingQtyBeforeCurrentPeriod(eq(cid), eq(c.getTime()))).thenReturn(q);
		scnService.novationReady();
	}
*/
}
