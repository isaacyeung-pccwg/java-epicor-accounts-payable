package com.pccwglobal.epicor.proxy.epicor.client;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceExpTGLC;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetByIDResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetLegalNumberOptsResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceHeader;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceReturnObj;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorGetAPInvHedTransferListRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorGetAPInvHedTransferListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorTransferAPInvoicesDs;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorTransferAPInvoicesRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorVoidLegalNumberRequest;

import reactor.core.publisher.Mono;

@Component
public class IsSvcClientImpl extends BaseClient implements IsSvcClient {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public EpicorAPInvoiceHeader createAPInvoiceHeader(String companyId, EpicorAPInvoiceHeader request) {
		logger.debug("createAPInvoiceHeader");
		logger.debug(request.toString());
		EpicorAPInvoiceHeader response =
				getWebClient()
						.post()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getCreateAPInvoiceHeader())
								.build(companyId))
								.body(Mono.just(request), EpicorAPInvoiceHeader.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceHeader.class)
								.block();
		logger.debug("createAPInvoiceHeader called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public EpicorAPInvoiceHeader updateAPInvoiceHeader(String companyId, EpicorAPInvoiceHeader request) {
		logger.debug("updateAPInvoiceHeader");
		logger.debug(request.toString());
		EpicorAPInvoiceHeader response =
				getWebClient()
						.patch()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getUpdateAPInvoiceHeader())
								.build(companyId, request.getCompany(), request.getVendorNum(), request.getInvoiceNum()))
								.body(Mono.just(request), EpicorAPInvoiceHeader.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceHeader.class)
								.block();
		logger.debug("updateAPInvoiceHeader called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public EpicorAPInvoiceGetLegalNumberOptsResponse getLegalNumberOpts(String companyId, EpicorLegalNumRequest request) {
		logger.debug("getLegalNumberOpts");
		logger.debug(request.toString());
		EpicorAPInvoiceGetLegalNumberOptsResponse response =
				getWebClient()
				.post()
				.uri(uriBuilder -> uriBuilder
						.path(getProps().getUri().getGetLegalNumberOpts())
						.build(companyId))
						.body(Mono.just(request), EpicorLegalNumRequest.class)
						.retrieve()
						.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
						.bodyToMono(EpicorAPInvoiceGetLegalNumberOptsResponse.class)
						.block();
		logger.debug("getLegalNumberOpts called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public EpicorLegalNumResponse assignLegalNumber(String companyId, EpicorLegalNumRequest request) {
		logger.debug("assignLegalNumber");
		logger.debug(request.toString());
		EpicorLegalNumResponse response =
				getWebClient()
						.post()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getAssignLegalNumber())
								.build(companyId))
								.body(Mono.just(request), EpicorLegalNumRequest.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorLegalNumResponse.class)
								.block();
		logger.debug("assignLegalNumber called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public void voidLegalNumber(String companyId, EpicorVoidLegalNumberRequest request) {
		logger.debug("voidLegalNumber");
		logger.debug(request.toString());
				getWebClient()
				.post()
				.uri(uriBuilder -> uriBuilder
						.path(getProps().getUri().getVoidLegalNumber())
						.build(companyId))
						.body(Mono.just(request), EpicorVoidLegalNumberRequest.class)
						.retrieve()
						.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
						.bodyToMono(EpicorAPInvoiceReturnObj.class)
						.block();
		logger.debug("voidLegalNumber called");
	}

	@Override
	public void createAPInvoiceDetail(String companyId, EpicorAPInvoiceDetail request) {
		logger.debug("createAPInvoiceDetail");
		logger.debug(request.toString());
				getWebClient()
						.post()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getCreateAPInvoiceDetail())
								.build(companyId))
								.body(Mono.just(request), EpicorAPInvoiceDetail.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceDetail.class)
								.block();
		logger.debug("createAPInvoiceDetail called");
	}

	@Override
	public void createAPInvoiceDetails(String companyId, EpicorAPInvoiceHeader request) {
		logger.debug("createAPInvoiceDetails");
		logger.debug(request.toString());
				getWebClient()
						.patch()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getUpdateAPInvoiceHeader())
								.build(companyId, request.getCompany(), request.getVendorNum(), request.getInvoiceNum()))
								.body(Mono.just(request), EpicorAPInvoiceHeader.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceHeader.class)
								.block();
		logger.debug("createAPInvoiceDetails called");
	}

	@Override
	public EpicorUpdateMasterResponse updateMaster(String companyId, EpicorUpdateMasterRequest request) {
		logger.debug("updateMaster");
		logger.debug(request.toString());
		EpicorUpdateMasterResponse response =
				getWebClient()
						.post()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getUpdateMaster())
								.build(companyId))
								.body(Mono.just(request), EpicorUpdateMasterRequest.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorUpdateMasterResponse.class)
								.block();
		logger.debug("updateMaster called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public void updateAPInvoiceDetails(String companyId, EpicorAPInvoiceDetail request) {
		logger.debug("updateAPInvoiceDetails");
		logger.debug(request.toString());
				getWebClient()
						.patch()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getUpdateAPInvoiceDetail())
								.build(companyId, request.getCompany(), request.getVendorNum(), request.getInvoiceNum(), request.getInvoiceLine()))
								.body(Mono.just(request), EpicorAPInvoiceDetail.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceDetail.class)
								.block();
		logger.debug("updateAPInvoiceDetails called");
	}

	@Override
	public EpicorAPInvoiceGetByIDResponse getAPInvoiceByID(String companyId, Integer vendorNum, String invoiceNum) {
		logger.debug("getAPInvoiceByID");
		logger.debug("companyId: [" + companyId + "], vendorNum: [" + vendorNum + "], invoiceNum: [" + invoiceNum + "]");
		final String url = buildUrl(getProps().getUri().getGetAPInvoiceByID(), companyId, vendorNum, invoiceNum);
		ResponseEntity<EpicorAPInvoiceGetByIDResponse> response =
				getRestTemplate().getForEntity(
						getUriComponentsBuilder(getProps().getUri().getGetAPInvoiceByID())
							.queryParam("vendorNum", vendorNum).queryParam("invoiceNum", invoiceNum).build(companyId), EpicorAPInvoiceGetByIDResponse.class);
		logger.debug("getAPInvoiceByID called");
		logger.debug("{}", response.getBody());
		return response.getBody();
	}

	@Override
	public EpicorAPInvoiceExpTGLC createAPInvoiceExpTGLC(String companyId, EpicorAPInvoiceExpTGLC request) {
		logger.debug("createAPInvoiceExpTGLC");
		logger.debug(request.toString());
		EpicorAPInvoiceExpTGLC response =
				getWebClient()
						.post()
						.uri(uriBuilder -> uriBuilder
								.path(getProps().getUri().getCreateAPInvoiceExpTGLC())
								.build(companyId))
								.body(Mono.just(request), EpicorAPInvoiceExpTGLC.class)
								.retrieve()
								.onStatus(HttpStatus::isError, errorResponse -> Mono.error(new ResponseStatusException(errorResponse.statusCode())))
								.bodyToMono(EpicorAPInvoiceExpTGLC.class)
								.block();
		logger.debug("createAPInvoiceExpTGLC called");
		logger.debug("{}", response);
		return response;
	}

	@Override
	public List<EpicorAPInvoiceHeader> getListByGroupIDAndInvoiceNum(String company, String groupId, String invoiceNum) {
		logger.debug("getListByGroupIDAndInvoiceNum, company={}, groupId={}, invoiceNum={}", company, groupId, invoiceNum);
		final String whereClause = String.format("GroupID = '%s' AND Posted = false AND InvoiceNum = '%s'", groupId, invoiceNum);
		final URI url = getUriComponentsBuilder(getProps().getUri().getApInvoiceSvcGetList())
				.queryParam("whereClause", whereClause)
				.queryParam("pageSize", 0)
				.queryParam("absolutePage", 1)
				.build(company);
		logger.debug("{}", url);
		ResponseEntity<EpicorAPInvoiceGetListResponse> response =
				getRestTemplate().getForEntity(url, EpicorAPInvoiceGetListResponse.class);
		logger.debug("getListByGroupIDAndInvoiceNum called");
		logger.debug("{}", response);
		return response.getBody().getReturnObj().getAPInvHedList();
	}

	@Override
	public EpicorTransferAPInvoicesDs getAPInvHedTransferList(String company, EpicorAPInvoiceHeader apInvHed, String fromGroupId) {
		logger.debug("getAPInvHedTransferList, company={}, apInvHed={}, fromGroupId={}", company, apInvHed, fromGroupId);
		EpicorGetAPInvHedTransferListRequest request =
				EpicorGetAPInvHedTransferListRequest
						.builder()
						.groupID(fromGroupId)
						.ds(EpicorTransferAPInvoicesDs.builder().aPInvHedList(Collections.singletonList(apInvHed)).build())
						.build();
		final String url = buildUrl(getProps().getUri().getApInvoiceSvcGetAPInvHedTransferList(), company);
		ResponseEntity<EpicorGetAPInvHedTransferListResponse> response =
			getRestTemplate().postForEntity(url, request, EpicorGetAPInvHedTransferListResponse.class);
		logger.debug("getAPInvHedTransferList called");
		logger.debug("response = {}", response);
		return response.getBody().getParameters().getDs();
	}

	@Override
	public void transferApInvoices(String company, EpicorTransferAPInvoicesDs ds, String fromGroupId, String toGroupId) {
		logger.debug("transferApInvoices, company={}, ds={}, fromGroupId={}, toGroupId={}",
				company, ds, fromGroupId, toGroupId);
		EpicorTransferAPInvoicesRequest request =
				EpicorTransferAPInvoicesRequest
						.builder()
						.transferGroupID(toGroupId)
						.currentGroupID(fromGroupId)
						.ds(ds)
						.build();
		final String url = buildUrl(getProps().getUri().getApInvoiceSvcTransferAPInvoices(), company);
		getRestTemplate().postForEntity(url, request, Void.class);
		logger.debug("transferApInvoices called");
	}

}
