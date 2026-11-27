package com.pccwglobal.epicor.proxy.web.controller;

import com.pccwglobal.epicor.proxy.service.PrService;
import com.pccwglobal.epicor.proxy.web.controller.request.CreatePrHeaderRequest;
import com.pccwglobal.epicor.proxy.web.controller.response.CreatePRResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
public class PrController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    final PrService prService;

    public PrController(PrService prService) {
        this.prService = prService;
    }

    @PostMapping("/pr")
    public CreatePRResponse createPr(@RequestBody CreatePrHeaderRequest request) {
        logger.info("createPr, request={}", request);
        Integer prId = prService.createPr(request);
        logger.info("PR ID: {}", prId);
        return CreatePRResponse.builder().prId(prId).build();
    }

    @PostMapping("/pr/CreatePR")
    public CreatePRResponse createServiceOrderPr(
            @RequestParam(value = "serviceorder", required = false) String serviceorder,
            @RequestBody CreatePrHeaderRequest request) {

        logger.info("createPr, request={}, serviceorder={}", request, serviceorder);
        Boolean isInterCom = StringUtils.equals("InterCom", serviceorder);
        Integer prId = prService.createPr(request, isInterCom);
        logger.info("PR ID: {}", prId);
//        prService.asyncPostCreatePr(prId, isInterCom);
        return CreatePRResponse.builder().prId(prId).build();
    }

    @PostMapping("/pr/{prId}/CreatePO")
    public void CreatePO(
            @PathVariable("prId") Integer prId) {
        logger.info("CreatePO, prId={}", prId);
        prService.createPO(prId);
    }

    @PostMapping("/pr/{prId}/CreateCI")
    public void CreateCI(
            @PathVariable("prId") Integer prId) {
        logger.info("CreateCI, prId={}", prId);
        prService.createCI(prId);
    }
    @PostMapping("/pr/{prId}/AutoReceiveCI")
    public void AutoReceiveCI(
            @PathVariable("prId") Integer prId,
            @RequestParam(value = "maxLine", required = false) Integer maxLine) {
        logger.info("AutoReceiveCI, prId={}, maxLine={}", prId, maxLine);
        prService.autoReceiveCI(prId, maxLine);
    }

    @PostMapping("/pr/{prId}/PostCreateAsync")
    public void postCreateAsync(
            @PathVariable("prId") Integer prId,
            @RequestParam(value = "maxLine", required = false) Integer maxLine) {
        logger.info("postCreateAsync, prId={}", prId);
        prService.postCreateAsync(prId, maxLine);
    }
}
