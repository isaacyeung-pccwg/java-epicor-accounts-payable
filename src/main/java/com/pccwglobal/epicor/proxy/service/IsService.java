package com.pccwglobal.epicor.proxy.service;

import java.util.Date;
import java.util.List;

import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsRequest;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsResponse;

public interface IsService {

	void batchHandshake();

	boolean handshake(String isid);

	boolean delete(String companyId, String invoiceNum, String vendorCode, String reason);

	boolean unlockGroup(String companyId, String groupid);

	List<String> apInvGrpSvcList(String companyId);

	GenerateIsResponse generateInvoice(GenerateIsRequest request);

	void createIS(String serviceorder, Date execDate);

	void createV2IS(String serviceorder);

	void createV2CreditNote(String serviceorder);

	void processCreateIS(String serviceorder, Date execDate);

//	void processV2CreateIS(String serviceorder, String identifier);

//	void processV2CreateCreditNote(String serviceorder, String identifier);

	void retrieveServOrderIsList();

	void updateServOrderIsStatus();

	void importInvoice(String identifier);

}
