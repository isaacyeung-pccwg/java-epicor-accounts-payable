package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.baml.BAMLApInvoice;

public interface EcService {
    boolean generateVoucher(String ecRefNum);

    void asyncGenerateVoucher(String ecRefNum);

    boolean transferInvoiceToAnotherGroup(String company, Integer vendorNum, String invoiceNum, String fromGroupId, String toGroupId);
}
