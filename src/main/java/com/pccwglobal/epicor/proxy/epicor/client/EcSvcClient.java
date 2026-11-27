package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.*;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.baml.FindEcApInvoiceResult;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.legalnumber.LegalNumGenOpt;

import java.util.List;

public interface EcSvcClient {
    List<LegalNumGenOpt> getOptByInvoiceNum(String company, String groupId, Integer vendorNum, String invoiceNum);

    void assignLegalNumber(String company, String groupId, Integer vendorNum, String invoiceNum);

    void createApInvoice(EpicorECAPInvoice apInvoice);

    List<APInvExpTGLC> getApInvExpTGLC(String company, Integer vendorNum, String invoiceNum);

    APInvHed getAPInvHed(String company, Integer vendorNum, String invoiceNum);

    void updateApInvExpTGLC(String company, UpdateMasterRequest request);

    List<APInvHed> getListByGroupIDAndInvoiceNum(String company, String groupId, String invoiceNum);

    APInvHedListTableset getAPInvHedTransferList(String company, APInvHed apInvHed, String fromGroupId);

    void transferApInvoices(String company, APInvHedListTableset ds, String fromGroupId, String toGroupId);

    APInvoiceTableset getAPInvoiceTableset(String company, Integer vendorNum, String invoiceNum);

    EpicorECAPInvoice getAPInvoiceHeader(String company, Integer vendorNum, String invoiceNum);

    EpicorECAPInvoice updateAPInvoiceHeader(String company, Integer vendorNum, String invoiceNum, EpicorECAPInvoice header);
}
