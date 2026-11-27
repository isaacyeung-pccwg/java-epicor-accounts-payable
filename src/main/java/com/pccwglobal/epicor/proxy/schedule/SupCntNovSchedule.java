package com.pccwglobal.epicor.proxy.schedule; 

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.pccwglobal.epicor.proxy.service.SupCntNovService;

@Component
public class SupCntNovSchedule {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	SupCntNovService scnService;
/*
	@Scheduled(cron = "1 1 1 * * ?")
	public void novationReady() {
		logger.info("novationReady by scheduler");
		scnService.novationReady();
		logger.info("END - novationReady by scheduler");
	}
*/
}
