package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.po.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PoSvcClientImpl extends BaseClient implements PoSvcClient {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public PoHeader getById(String company, Integer id) {
        logger.debug("getPOByID, company={}, id={}", company, id);

        final String url = buildUrl(getProps().getUri().getGetPOByID(), company, company, id);

        ResponseEntity<PoHeader> response =
                getRestTemplate()
                        .getForEntity(url, PoHeader.class);

        return response.getBody();
    }

    @Override
    public List<PoDetail> getDetailsById(String company, Integer id) {
        logger.debug("getDetailsById, company={}, id={}", company, id);

        final String url = buildUrl(getProps().getUri().getGetPODetailsByID(), company, company, id);

        ResponseEntity<GetPoDetailsResponse> response =
                getRestTemplate()
                        .getForEntity(url, GetPoDetailsResponse.class);

        return response.getBody().getDetails();
    }

    @Override
    public PoHeader createPo(String company, PoRequest request) {
        logger.debug("createPo, company={}, request={}", company, request);

        final String url = buildUrl(getProps().getUri().getCreatePO(), company);

        ResponseEntity<PoHeader> response =
                getRestTemplate()
                        .postForEntity(url, request, PoHeader.class);

        return response.getBody();
    }

    @Override
    public void approvePo(Integer id, ApprovePoRequest request) {
        logger.debug("approvePo, id={}, request={}", id, request);

        final String url = buildUrl(getProps().getUri().getUpdatePO(), request.getCompany(), request.getCompany(), id);

        getRestTemplate()
                .patchForObject(url, request, Void.class);
    }

    @Override
    public void close(String company, Integer id) {
        logger.debug("close, company={}, id={}", company, id);
        final String url = buildUrl(getProps().getUri().getPoSvcCloseOrder(), company);
        getRestTemplate()
                .postForEntity(url, CloseOrderRequest.builder().poId(id).build(), Void.class);
    }

    @Override
    public PORel getPORel(String company, Integer id, Integer lineNum, Integer relNum) {
        logger.debug("close, company={}, id={}, lineNum={}, relNum={}", company, id, lineNum, relNum);
        final String url = buildUrl(getProps().getUri().getPoSvcPORels(), company, company, id, lineNum, relNum);
        return getRestTemplate().getForEntity(url, PORel.class).getBody();
    }

    @Override
    public void patchPORel(String company, Integer id, Integer lineNum, Integer relNum, PORel poRel) {
        logger.debug("close, company={}, id={}, lineNum={}, relNum={}", company, id, lineNum, relNum);
        final String url = buildUrl(getProps().getUri().getPoSvcPORels(), company, company, id, lineNum, relNum);
        getRestTemplate().patchForObject(url, poRel, Void.class);
    }
}
