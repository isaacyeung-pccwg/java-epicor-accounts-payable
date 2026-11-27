package com.pccwglobal.epicor.proxy.epicor.client;

import java.util.List;

import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceExpTGLC;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetByIDResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetLegalNumberOptsResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceHeader;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorTransferAPInvoicesDs;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorVoidLegalNumberRequest;

public interface IsSvcClient {

	EpicorAPInvoiceHeader createAPInvoiceHeader(String companyId, EpicorAPInvoiceHeader request);

	EpicorAPInvoiceHeader updateAPInvoiceHeader(String companyId, EpicorAPInvoiceHeader request);

	EpicorAPInvoiceGetLegalNumberOptsResponse getLegalNumberOpts(String companyId, EpicorLegalNumRequest request);

	EpicorLegalNumResponse assignLegalNumber(String companyId, EpicorLegalNumRequest request);

	void voidLegalNumber(String companyId, EpicorVoidLegalNumberRequest request);

	void createAPInvoiceDetail(String companyId, EpicorAPInvoiceDetail request);

	void createAPInvoiceDetails(String companyId, EpicorAPInvoiceHeader request);

	EpicorUpdateMasterResponse updateMaster(String companyId, EpicorUpdateMasterRequest request);

	void updateAPInvoiceDetails(String companyId, EpicorAPInvoiceDetail request);

	EpicorAPInvoiceGetByIDResponse getAPInvoiceByID(String companyId, Integer vendorNum, String invoiceNum);

	EpicorAPInvoiceExpTGLC createAPInvoiceExpTGLC(String companyId, EpicorAPInvoiceExpTGLC request);

	List<EpicorAPInvoiceHeader> getListByGroupIDAndInvoiceNum(String company, String groupId, String invoiceNum);

	EpicorTransferAPInvoicesDs getAPInvHedTransferList(String company, EpicorAPInvoiceHeader apInvHed, String fromGroupId);

	void transferApInvoices(String company, EpicorTransferAPInvoicesDs ds, String fromGroupId, String toGroupId);

}
