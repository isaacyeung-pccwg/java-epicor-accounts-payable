package com.pccwglobal.epicor.proxy.web.controller;

import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.service.EcService;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.baml.BAMLApInvoice;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EcController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    final EcService ecService;

    public EcController(EcService ecService) {
        this.ecService = ecService;
    }

    @PostMapping("/ec/{ecRefNum}/handshake")
    @Operation(summary = "Handshake EC to EPICOR")
    public void handshake(@PathVariable("ecRefNum") String ecRefNum) {
        logger.info("handshake, ecRefNum={}", ecRefNum);
        ecService.generateVoucher(ecRefNum);
    }
}
