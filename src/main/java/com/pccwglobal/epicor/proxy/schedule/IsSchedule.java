package com.pccwglobal.epicor.proxy.schedule; 

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.pccwglobal.epicor.proxy.service.IsService;

@Component
public class IsSchedule {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	IsService isService;

	@Scheduled(cron = "48 48 8,12,20 * * ?")
	public void batchHandshake() {
		logger.info("batchHandshake by scheduler");
		isService.batchHandshake();
		logger.info("END - batchHandshake by scheduler");
	}

	@Scheduled(cron = "3 2 1 * * ?")
	public void retrieveServOrderIsList() {
		logger.info("retrieveServOrderIsList by scheduler");
		isService.retrieveServOrderIsList();
		logger.info("END - retrieveServOrderIsList by scheduler");
	}

	@Scheduled(cron = "1 2 3 * * ?")
	public void updateServOrderIsStatus() {
		logger.info("updateServOrderIsStatus by scheduler");
		isService.updateServOrderIsStatus();
		logger.info("END - updateServOrderIsStatus by scheduler");
	}

}
