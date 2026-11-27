package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.insight.InsightReceiveDetail;
import com.pccwglobal.epicor.proxy.web.controller.request.CreatePrHeaderRequest;

import java.util.Date;

public interface PrService {
    Integer createPr(CreatePrHeaderRequest headerRequest, Boolean isInterCo);
    Integer createPr(CreatePrHeaderRequest headerRequest);
	void receiveNRCCostItem(InsightReceiveDetail detail);
	void receiveMRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate);
	void receiveMRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate, Integer maxYear);
	void receiveNRCCostItem(InsightReceiveDetail detail, Date ciLastPaidDate);
	void postCreatePr(Integer prId);
	void createPO(Integer prId);
	void createCI(Integer prId);
	void autoReceiveCI(Integer prId, Integer maxLine);
	void postCreateAsync(Integer prId, Integer maxLine);
}
