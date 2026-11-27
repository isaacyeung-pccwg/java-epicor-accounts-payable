package com.pccwglobal.epicor.proxy.web.controller;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pccwglobal.epicor.proxy.service.IsService;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsRequest;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsResponse;

import io.swagger.v3.oas.annotations.Operation;

@Validated
@RestController
public class IsController {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	final IsService isService;

	public IsController (IsService isService) {
		this.isService = isService;
	}

	@Operation(summary = "Trigger IS Batch Handshake")
	@PostMapping("/is/batchHandshake")
	public void batchHandshake() {
		logger.info("IsController - batchHandshake");
		isService.batchHandshake();
		logger.info("END IsController - batchHandshake");
	}

	@Operation(summary = "Trigger IS Handshake")
	@PostMapping("/is/{isid}/handshake")
	public void handshake(@PathVariable("isid") String isid) {
		logger.info("IsController - handshake");
		isService.handshake(isid);
		logger.info("END IsController - handshake");
	}

	@Operation(summary = "Delete IS AP Invoice from EPICOR")
	@PostMapping("/is/{companyId}/delete/{invoiceNum}/{vendorNum}/{reason}")
	public void delete(@PathVariable("companyId") String companyId, @PathVariable("invoiceNum") String invoiceNum, @PathVariable("vendorNum") String vendorCode, @PathVariable("reason") String reason) {
		logger.info("IsController - delete");
		isService.delete(companyId, invoiceNum, vendorCode, reason);
		logger.info("END IsController - delete");
	}

	@Operation(summary = "Unlock AP Invoice Group in EPICOR")
	@PostMapping("/is/{companyId}/unlockGroup/{groupid}")
	public void unlockGroup(@PathVariable("companyId") String companyId, @PathVariable("groupid") String groupid) {
		logger.info("IsController - unlockGroup");
		isService.unlockGroup(companyId, groupid);
		logger.info("END IsController - unlockGroup");
	}

	@Operation(summary = "List AP Invoice Group in EPICOR")
	@GetMapping("/is/{companyId}/apInvGrpSvcList")
	public List<String> testApInvGrpSvcList(@PathVariable("companyId") String companyId) {
		logger.info("IsController - testApInvGrpSvcList");
		List<String> outList = isService.apInvGrpSvcList(companyId);
		logger.info("END IsController - testApInvGrpSvcList");
		return outList;
	}

	@Operation(summary = "Auto IS generation from SR for HoldCos")
	@PostMapping("/is/generateInvoice")
	public GenerateIsResponse generateInvoice(@RequestBody GenerateIsRequest request) {
		logger.info("IsController - generateInvoice");
		GenerateIsResponse response = isService.generateInvoice(request);
		Integer id = null;
		if (response != null)
			id = response.getId();
		logger.info("END IsController - generateInvoice (id: " + id + ")");
		return response;
	}

	@PostMapping("/is/CreateIS")
	public void createIS(@RequestParam String serviceorder, @RequestParam(value = "exec_date", required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date execDate) {
		logger.info("IsController - createIS");
		isService.createIS(serviceorder, execDate);
		logger.info("END IsController - createIS");
	}

	@PostMapping("/is/CreateV2IS")
	public void createV2IS(@RequestParam String serviceorder) {
		logger.info("IsController - createV2IS");
		isService.createV2IS(serviceorder);
		logger.info("END IsController - createV2IS");
	}

	@PostMapping("/is/CreateV2CreditNote")
	public void createV2CreditNote(@RequestParam String serviceorder) {
		logger.info("IsController - createV2CreditNote");
		isService.createV2CreditNote(serviceorder);
		logger.info("END IsController - createV2CreditNote");
	}

	@PostMapping("/is/ProcessCreateIS")
	public void processCreateIS(@RequestParam String serviceorder, @RequestParam(value = "exec_date", required = false) @DateTimeFormat(pattern="yyyy-MM-dd") Date execDate) {
		logger.info("IsController - processCreateIS");
		isService.processCreateIS(serviceorder, execDate);
		logger.info("END IsController - processCreateIS");
	}
/*
	@PostMapping("/is/ProcessV2CreateIS")
	public void processV2CreateIS(@RequestParam String serviceorder, @RequestParam String identifier) {
		logger.info("IsController - processV2CreateIS");
		isService.processV2CreateIS(serviceorder, identifier);
		logger.info("END IsController - processV2CreateIS");
	}
*/
	@PostMapping("/is/retrieveServOrderIsList")
	public void retrieveServOrderIsList() {
		logger.info("IsController - retrieveServOrderIsList");
		isService.retrieveServOrderIsList();
		logger.info("END IsController - retrieveServOrderIsList");
	}

	@PostMapping("/is/updateServOrderIsStatus")
	public void updateServOrderIsStatus() {
		logger.info("IsController - updateServOrderIsStatus");
		isService.updateServOrderIsStatus();
		logger.info("END IsController - updateServOrderIsStatus");
	}

}