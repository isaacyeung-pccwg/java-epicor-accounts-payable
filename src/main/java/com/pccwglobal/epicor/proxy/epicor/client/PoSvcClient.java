package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.po.*;

import java.util.List;

public interface PoSvcClient {
    PoHeader getById(String companyId, Integer id);

    PoHeader createPo(String companyId, PoRequest request);
    void approvePo(Integer id, ApprovePoRequest approvePoRequest);
    void close(String company, Integer id);

    List<PoDetail> getDetailsById(String companyId, Integer id);

    PORel getPORel(String company, Integer id, Integer lineNum, Integer relNum);

    void patchPORel(String company, Integer id, Integer lineNum, Integer relNum, PORel poRel);
}
