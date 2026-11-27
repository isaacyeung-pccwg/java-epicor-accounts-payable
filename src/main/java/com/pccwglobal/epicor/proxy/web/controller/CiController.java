package com.pccwglobal.epicor.proxy.web.controller;

import com.pccwglobal.epicor.proxy.service.CostItemService;
import com.pccwglobal.epicor.proxy.web.controller.request.TermCIRequest;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CiController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    final CostItemService costItemService;

    public CiController(CostItemService costItemService) {
        this.costItemService = costItemService;
    }

    @PostMapping("/ci/terminateCI")
    @Operation(summary = "Terminate CI")
    public void terminate(@RequestBody TermCIRequest termCIRequest) {
        logger.info("Terminate CI, termCIRequest={}", termCIRequest);
        costItemService.terminateCostItem(termCIRequest.getCiId(), termCIRequest.getTermDate(), termCIRequest.getUser());
    }
}
