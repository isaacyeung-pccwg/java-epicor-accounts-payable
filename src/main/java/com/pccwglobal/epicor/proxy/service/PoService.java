package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.epicor.po.PoDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoHeader;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPurchaseRequestHeader;

import java.util.List;

public interface PoService {
    boolean createPo(Integer prId, String user);

    boolean createPoForBudgetRequest(Integer prId, Integer brId, String user);

    PoHeader fetchByPoNum(String company, String poNum);

    void voidPo(String company, String poNum);

    List<PoDetail> fetchDetailsByPoNum(String company, String poNum);

    void asyncCreatePo(Integer prId, String user);

    boolean createCtPo(Integer ctId, String user);

    String createPoAndReturnPONo(InsightPurchaseRequestHeader insightPurchaseRequestHeader, String user);
}
