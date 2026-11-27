package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice.*;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.legalnumber.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Collections;
import java.util.List;

@Component
public class EcSvcClientImpl extends BaseClient implements EcSvcClient {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<LegalNumGenOpt> getOptByInvoiceNum(String company, String groupId, Integer vendorNum, String invoiceNum) {
        logger.debug("getOptByInvoiceNum, company={}, groupId={}, vendorNum={}, invoiceNum={}", company, groupId, vendorNum, invoiceNum);
        GetLegalNumberGenOptRequest request = new GetLegalNumberGenOptRequest();
        request.setDs(new GetLegalNumberGenOptDs());
        request.setInInvNum(invoiceNum);
        request.setInGroupID(groupId);
        request.setInVendor(vendorNum);

        final String url = buildUrl(getProps().getUri().getGetLegalNumberOpts(), company);
        ResponseEntity<GetLegalNumberGenOptResponse> response =
                getRestTemplate().postForEntity(url, request, GetLegalNumberGenOptResponse.class);
        return response.getBody().getParameters().getDs().getLegalNumGenOpts();
    }

    @Override
    public void assignLegalNumber(String company, String groupId, Integer vendorNum, String invoiceNum) {
        logger.debug("assignLegalNumber, company={}, groupId={}, vendorNum={}, invoiceNum={}", company, groupId, vendorNum, invoiceNum);
        List<LegalNumGenOpt> opts = getOptByInvoiceNum(company, groupId, vendorNum, invoiceNum);

        AssignLegalNumberRequest request = new AssignLegalNumberRequest();
        GetLegalNumberGenOptDs ds = new GetLegalNumberGenOptDs();
        ds.setLegalNumGenOpts(opts);
        request.setDs(ds);
        request.setInInvNum(invoiceNum);
        request.setInGroupID(groupId);
        request.setInVendor(vendorNum);

        final String url = buildUrl(getProps().getUri().getApInvoiceSvcAssignLegalNumber(), company);
        getRestTemplate().postForEntity(url, request, Void.class);
    }

    @Override
    public void createApInvoice(EpicorECAPInvoice apInvoice) {
        final String url = buildUrl(getProps().getUri().getCreateAPInvoiceHeader(), apInvoice.getCompany());
        getRestTemplate().postForEntity(url, apInvoice, Void.class);
    }

    @Override
    public List<APInvExpTGLC> getApInvExpTGLC(String company, Integer vendorNum, String invoiceNum) {
        logger.debug("getExistingAPInvExpTGLC, company={}, vendorNum={}, invoiceNum={}", company, vendorNum, invoiceNum);
        ResponseEntity<GetByIDResponse> response =
                getRestTemplate().getForEntity(
                        getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcGetByID())
                                .queryParam("vendorNum", vendorNum)
                                .queryParam("invoiceNum", invoiceNum)
                                .build(company), GetByIDResponse.class);
        return response.getBody().getReturnObj().getApInvExpTGLCs();
    }

    @Override
    public APInvHed getAPInvHed(String company, Integer vendorNum, String invoiceNum) {
        logger.debug("getExistingAPInvExpTGLC, company={}, vendorNum={}, invoiceNum={}", company, vendorNum, invoiceNum);
        ResponseEntity<GetByIDResponse> response =
                getRestTemplate().getForEntity(
                        getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcGetByID())
                                .queryParam("vendorNum", vendorNum)
                                .queryParam("invoiceNum", invoiceNum)
                                .build(company), GetByIDResponse.class);
        return response.getBody().getReturnObj().getApInvHed().get(0);
    }

    @Override
    public void updateApInvExpTGLC(String company, UpdateMasterRequest request) {
        logger.debug("updateAPInvExpTGLC, company={}, request={}", company, request);
        getRestTemplate().postForEntity(
                getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcUpdateMaster()).build(company), request, Void.class);
    }

    @Override
    public List<APInvHed> getListByGroupIDAndInvoiceNum(String company, String groupId, String invoiceNum) {
        logger.debug("getListByGroupIDAndInvoiceNum, company={}, groupId={}, invoiceNum={}", company, groupId, invoiceNum);
        final String whereClause = String.format("GroupID = '%s' AND Posted = false AND InvoiceNum = '%s'", groupId, invoiceNum);
        final URI url = getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcGetList())
                .queryParam("whereClause", whereClause)
                .queryParam("pageSize", 0)
                .queryParam("absolutePage", 1)
                .build(company);
        logger.debug("{}", url);
        ResponseEntity<GetListResponse> response =
                getRestTemplate().getForEntity(url, GetListResponse.class);
        return response.getBody().getReturnObj().getApInvHedList();

    }

    @Override
    public APInvHedListTableset getAPInvHedTransferList(String company, APInvHed apInvHed, String fromGroupId) {
        logger.debug("getAPInvHedTransferList, company={}, apInvHed={}, fromGroupId={}", company, apInvHed, fromGroupId);
        GetAPInvHedTransferListRequest request =
                GetAPInvHedTransferListRequest
                        .builder()
                        .groupID(fromGroupId)
                        .ds(APInvHedListTableset.builder().apInvHedList(Collections.singletonList(apInvHed)).build())
                        .build();
        final String url = buildUrl(getProps().getUri().getApInvoiceSvcGetAPInvHedTransferList(), company);
        ResponseEntity<GetAPInvHedTransferListResponse> response =
            getRestTemplate().postForEntity(url, request, GetAPInvHedTransferListResponse.class);
        logger.debug("response = {}", response);
        return response.getBody().getParameters().getDs();
    }

    @Override
    public void transferApInvoices(String company, APInvHedListTableset ds, String fromGroupId, String toGroupId) {
        logger.debug("transferApInvoices, company={}, ds={}, fromGroupId={}, toGroupId={}",
                company, ds, fromGroupId, toGroupId);
        TransferAPInvoicesRequest request =
                TransferAPInvoicesRequest
                        .builder()
                        .transferGroupID(toGroupId)
                        .currentGroupID(fromGroupId)
                        .ds(ds)
                        .build();
        final String url = buildUrl(getProps().getUri().getApInvoiceSvcTransferAPInvoices(), company);
        getRestTemplate().postForEntity(url, request, Void.class);
    }

    @Override
    public APInvoiceTableset getAPInvoiceTableset(String company, Integer vendorNum, String invoiceNum) {
        logger.debug("getAPInvoiceTableset, company={}, vendorNum={}, invoiceNum={}", company, vendorNum, invoiceNum);
        ResponseEntity<GetByIDResponse> response =
                getRestTemplate().getForEntity(
                        getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcGetByID())
                                .queryParam("vendorNum", vendorNum)
                                .queryParam("invoiceNum", invoiceNum)
                                .build(company), GetByIDResponse.class);
        return response.getBody().getReturnObj();
    }

    @Override
    public EpicorECAPInvoice getAPInvoiceHeader(String company, Integer vendorNum, String invoiceNum) {
        logger.debug("getAPInvoiceHeader, company={}, vendorNum={}, invoiceNum={}",
                company, vendorNum, invoiceNum);

        final String url = buildUrl(getProps().getUri().getGetAPInvoiceHeader(), company, company, vendorNum, invoiceNum);
        ResponseEntity<EpicorECAPInvoice> response = getRestTemplate().getForEntity(url, EpicorECAPInvoice.class);
        return response.getBody();
    }

    @Override
    public EpicorECAPInvoice updateAPInvoiceHeader(String company, Integer vendorNum, String invoiceNum, EpicorECAPInvoice header) {
        logger.debug("updateAPInvoiceHeader, company={}, vendorNum={}, invoiceNum={}, header={}",
                company, vendorNum, invoiceNum, header);
        final String url = buildUrl(getProps().getUri().getUpdateAPInvoiceHeader(), company, company, vendorNum, invoiceNum);
        return getRestTemplate().patchForObject(url, header, EpicorECAPInvoice.class);
    }
}
