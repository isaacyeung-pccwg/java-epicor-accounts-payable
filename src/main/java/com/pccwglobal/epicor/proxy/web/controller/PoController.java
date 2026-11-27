package com.pccwglobal.epicor.proxy.web.controller;

import com.pccwglobal.epicor.proxy.service.PoService;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.po.PoHeader;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.validation.constraints.Pattern;
import java.util.List;

@Validated
@RestController
public class PoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    final PoService poService;

    public PoController(PoService poService) {
        this.poService = poService;
    }

    final String PO_NUM_PATTERN = "PO\\d{9}";

    @Operation(summary = "Fetch PO from EPICOR")
    @GetMapping("/po/{company}/{poNum}")
    public PoHeader fetchByPoNum(@PathVariable("company") String company,
                                 @PathVariable("poNum") @Pattern(regexp = PO_NUM_PATTERN) String poNum) {
        logger.info("fetchByPoNum, poNum={}", poNum);
        PoHeader header = poService.fetchByPoNum(company, poNum);
        if (header == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return header;
    }

    @Operation(summary = "Void PO from EPICOR")
    @PostMapping("/po/{company}/{poNum}/void")
    public void voidPo(@PathVariable("company") String company,
                       @PathVariable("poNum") @Pattern(regexp = PO_NUM_PATTERN) String poNum) {
        logger.info("voidPo, poNum={}", poNum);
        poService.voidPo(company, poNum);
    }

    @Operation(summary = "Fetch PO Details from EPICOR")
    @GetMapping("/po/{company}/{poNum}/details")
    public List<PoDetail> fetchDetailsByPoNum(@PathVariable("company") String company,
                                              @PathVariable("poNum") @Pattern(regexp = PO_NUM_PATTERN) String poNum) {
        logger.info("fetchByPoNum, poNum={}", poNum);
        return poService.fetchDetailsByPoNum(company, poNum);
    }

    @Operation(summary = "Create PO in EPICOR")
    @PostMapping("/po/create")
    public void createPo(@RequestParam("prId") Integer prId) {
        logger.info("createPo, prId={}", prId);
        poService.createPo(prId, "api");
    }

    @Operation(summary = "Trigger PR PO Handshake")
    @PostMapping("/pr/{prId}/handshake")
    public void handshake(@PathVariable("prId") Integer prId, @RequestHeader("username") String user) {
        logger.info("handshake, prId={}, username={}", prId, user);
        poService.asyncCreatePo(prId, user);
    }
}
