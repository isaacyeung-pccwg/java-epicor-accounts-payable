package com.pccwglobal.epicor.proxy.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pccwglobal.epicor.proxy.service.SupCntNovService;

import io.swagger.v3.oas.annotations.Operation;

@Validated
@RestController
public class SupCntNovController {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	final SupCntNovService scnService;

	public SupCntNovController(SupCntNovService scnService) {
		this.scnService = scnService;
	}

	@Operation(summary = "Trigger Supplier Contract Novation process without identifier")
	@PostMapping("/scn/novationReady")
	public void novationReady() {
		logger.info("SupCntNovController - novationReady");
		scnService.novationReady();
		logger.info("END SupCntNovController - novationReady");
	}

	@Operation(summary = "Trigger Supplier Contract Novation process with identifier")
	@PostMapping("/scn/{identifier}/process")
	public void process(@PathVariable("identifier") String identifier) {
		logger.info("SupCntNovController - process (" + identifier + ")");
		scnService.process(identifier);
		logger.info("END SupCntNovController - process (" + identifier + ")");
	}

}
