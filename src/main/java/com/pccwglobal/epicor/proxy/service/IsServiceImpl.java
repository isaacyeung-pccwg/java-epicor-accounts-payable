package com.pccwglobal.epicor.proxy.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
//import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pccwglobal.epicor.proxy.constant.APInvoiceGroup;
import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.CurrencySvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.IsSvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.exception.ApException;
import com.pccwglobal.epicor.proxy.jdbc.mapper.CostItemMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.InvoiceSettlementMapper;
import com.pccwglobal.epicor.proxy.jdbc.mapper.PurchaseRequestMapper;
import com.pccwglobal.epicor.proxy.util.CommonUtil;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvHedTransfer;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceDetail;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceExp;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceExpTGLC;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetByIDResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceGetLegalNumberOptsResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorAPInvoiceHeader;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCurrency;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumDsIn;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumGenOpts;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorLegalNumResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorTransferAPInvoicesDs;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterDs;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorUpdateMasterResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorVoidLegalNumberRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListValue;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.UnlockGroupRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsMatchedItem;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsRequest;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsRequestItem;
import com.pccwglobal.epicor.proxy.vo.insight.GenerateIsResponse;
import com.pccwglobal.epicor.proxy.vo.insight.InsightCoEntities;
import com.pccwglobal.epicor.proxy.vo.insight.InsightEpicorPayMethod;
import com.pccwglobal.epicor.proxy.vo.insight.InsightGenericCode;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoInvcCreditRpt;
//import com.pccwglobal.epicor.proxy.vo.insight.InsightGenericCode;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrder;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderCreateIs;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderIs;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderIsLine;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoServOrderTaxConfig;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsApinpcdt;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsApinpchg;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsInvLine;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsInvoice;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsInvoiceUpload;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsMatchCI;
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsMatchReceipt;
//import com.pccwglobal.epicor.proxy.vo.insight.InsightIsVoucher;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcActFlow;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcEventLog;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcReceipts;
import com.pccwglobal.epicor.proxy.vo.insight.InsightRefVATCode;

@Service
public class IsServiceImpl implements IsService {

	private static final Logger logger = LoggerFactory.getLogger(IsServiceImpl.class);
	private static final int VOUCHER = 4091;
	private static final int DEBIT_MEMO = 4092;
	private static final String GROUP_ID_STAGING = APInvoiceGroup.STAGING;
	private static final String DOCUMENT_TYPE_VOICE = "AP-Invoice-V";
	private static final String DOCUMENT_TYPE_DEBIT_MEMO_VOICE = "AP-DM-V";
	private static final String DOCUMENT_TYPE_NETCO = "AP-Inv-Net";
	private static final String DOCUMENT_TYPE_SERVCO = "AP-Inv-Serv";
	private static final String DOCUMENT_TYPE_TECHCO = "AP-Inv-Tech";
	private static final String DOCUMENT_TYPE_DEBIT_MEMO_NETCO = "AP-DM-Net";
	private static final String DOCUMENT_TYPE_DEBIT_MEMO_SERVCO = "AP-DM-Serv";
	private static final String DOCUMENT_TYPE_DEBIT_MEMO_TECHCO = "AP-DM-Tech";
	private static final String ROW_MOD_DELETE = "D";
	private int LINE_ITEMS_BATCH_SIZE = 10;
//	private String DEFAULT_COA = "00000|0000|000000000|0000|0000000000|0000000000";
	private String[] DEFAULT_STARTING = "1,2,3,4,5".split(",");
	private static final String CODE_TYPE_SYS_DEFAULT = "SysDefault";
	private static final String CODE_CAT_HANDSHAKE_WAY = "HandShakeWay";
//	private static final String HANDSHAKE_WAY_APINVOICES = "APInvoices";
	private static final String HANDSHAKE_WAY_UPDATEMASTER = "UpdateMaster";
	private String handshakeWay = HANDSHAKE_WAY_UPDATEMASTER;
	private static final String CODE_CAT_HDSHK_MODE = "HDSHK_MODE";
	private static final String HDSHK_MODE_BATCH_JOB = "BATCH_JOB";
	private static final String HDSHK_MODE_INSTANT = "INSTANT";
	private String hdshkMode = HDSHK_MODE_BATCH_JOB;
	private int generalDecimals = 2;
	private static final String FILTER_CODE_LINE_TYPE_MISC = "LnTypeMisc";
	private static final String FILTER_CODE_LINE_TYPE_ASS = "LnTypeAss";
	private static final String FILTER_CODE_ASSET_MGT = "ISAssetMgt";
	private static final String FILTER_CODE_FIX_ASSET_CO_ENTITIES = "FACoEntity";
	private static final String FILTER_CODE_FIX_ASSET_CO_CODE = "FACoCode";
	private String lineTypeMiscellaneousBilling = "M";
	private String lineTypeAsset = "";
	private String assetGlcode = "";
	private Set<String> fixAssetCoCodes = new HashSet<String>();
	private static final String INVOICE_STATUS_SAVED = "Saved";
	private static final String INVOICE_STATUS_AWAITING_CN_VERIFICATION = "Awaiting CN Verification";
	private static final String INVOICE_STATUS_AWAITING_FOR_MATCHING = "Awaiting for Matching";
	private static final String INVOICE_STATUS_AWAITING_FIN_VERIFICATION = "Awaiting Fin. Verification";
//	private static final String INVOICE_STATUS_FIN_VERIFIED = "Fin. Verified";
	private static final Integer INV_CURRENT_STEP_SAVED = 1;
	private static final Integer INV_CURRENT_STEP_AWAITING_CN_VERIFICATION = 3;
	private static final Integer INV_CURRENT_STEP_AWAITING_FOR_MATCHING = 4;
	private static final Integer INV_CURRENT_STEP_AWAITING_FIN_VERIFICATION = 10;
//	private static final Integer INV_CURRENT_STEP_FIN_VERIFIED = 11;
	private static final Integer NEXT_PAYMENT_SEQ_DEFAULT = 1;
	private static final String NETTING_FLAG_NO = "NO";
	private static final String NETTING_FLAG_INTER_HOLDCOS = "Inter-HoldCos";
	private static final String ACT_FLOW_LEVEL_IND_IS = "IS";
	private static final String EVENT_LOG_LEVEL_IND_ISINV = "ISInv";
	private static final String EVENT_LOG_LEVEL_IND_ISINVLINE = "ISInvLine";
	private static final String EVENT_LOG_DOC_TYPE_INVOICE = "INVOICE";
	private static final String EVENT_LOG_DOC_TYPE_STATUS = "STATUS";
	private static final String EVENT_LOG_DESCRIPTION_DEFAULT = "Scanned invoice image";
	private static final Integer CURRENT_STEP_SAVED = 1;
	private static final Integer CURRENT_STEP_AWAITING_CN_VERIFICATION = 3;
	private static final Integer CURRENT_STEP_AWAITING_FOR_MATCHING = 4;
	private static final Integer CURRENT_STEP_AWAITING_FIN_VERIFICATION = 10;
//	private static final Integer CURRENT_STEP_FIN_VERIFIED = 11;
	private static final String RECORD_TYPE_CHARGE = "Charge";
	private static final String RECORD_TYPE_CN = "CN";
	private static final Integer INV_LINE_TAX_FLAG_DEFAULT = 0;
	private static final Integer INV_LINE_TAX_FLAG_TAX = 1;
	private static final Integer INV_LINE_TAX_FLAG_NW_OTHERS = 21;
	private static final String STATUS_CHANGE_BY_CREATOR = "Creator";
	private static final String STATUS_CHANGE_BY_FUNCTIONAL_VERIFIER = "Functional Verifier";
//	private static final String STATUS_CHANGE_BY_PAYMENT_PROCESSOR = "Payment Processor";
	private static final String EVENT_LOG_ACTION_SAVE = "";
	private static final String EVENT_LOG_ACTION_CONFIRM = "Confirm";
//	private static final String EVENT_LOG_ACTION_VERIFY = "Verify";
	private static final Integer TRANSACTION_COST_TAX = 1;
//	private static final String BUDGET_TYPE_CAPEX = "Capex";
//	private static final String UNIT_CODE_EA = "EA";
//	private static final String VOUCHER_NOTES_DEFAULT = "Handshake to Epicor";
//	private static final String POSTING_CODE_APCA01 = "APCA01";
//	private static final String BRANCH_CODE_NA = "na";
//	private static final String CLASS_CODE_OP_OTHER = "OP-OTHER";
//	private static final String TAX_CODE_NA = "na";
//	private static final String RATE_TYPE_BUY = "BUY";
//	private static final String APPROVAL_CODE_NA = "na";
//	private static final String USER_TRX_TYPE_CODE_STANDARD = "STANDARD";
//	private static final String USER_TRX_TYPE_CODE_D_MEMO = "D_MEMO";
//	private static final String LOCATION_CODE_NA = "na";
//	private static final String CODE_TYPE_APCUTOFF = "APCUTOFF";
	private static final String CODE_CAT_IS_TRX_CODE = "ISTrxCode";
//	private static final String CODE_CAT_VOUCHER = "Voucher";
	private static final String STATE_AWAITING_FIN_VERIFY = "AWAITING_FIN_VERIFY";
//	private static final String STATE_ERROR_GEN_INVOICE = "ERROR_GEN_INVOICE";
	private static final String STATE_RECORDS_CREATED = "RECORDS_CREATED";
	private static final String STATE_ERROR_CREATE_IS = "ERROR_CREATE_IS";
	private static final String STATE_WARNING_CREATE_IS = "WARNING_CREATE_IS";
	private static final String ITEM_STATUS_ACTIVE = "Active";
	private static final String SERVICE_ORDER_INTER_COM = "InterCom";
	private int MAX_LINE_ITEMS_SIZE = 500;
	private static final String CODE_CAT_MAX_INV_LINE = "MAX_INV_LINE";
	private static final String CODE_TYPE_IS_CHECK = "ISCheck";
	private static final String CODE_CAT_IS_HANDSHAKE = "ISHandShake";
	private static final String FILTER_CODE_VOICE = "VOICE";
	private static final String FILTER_CODE_NORMAL = "NORMAL";
	private static final String FILTER_CODE_DATEFORMAT = "DATEFORMAT";
	private String voiceGroupIdPrefix = "Vo";
	private String normalGroupIdPrefix = "IS";
	private String groupDateFormatStr = "yyMMdd";
	private static final String STATE_AWAITING_FOR_MATCHING = "AWAITING_FOR_MATCHIN";
	private static final String INVC_CREDIT_RPT_TYPE_INVC = "INVC";
	private static final String INVC_CREDIT_RPT_TYPE_CN = "CN";
//	private static final String TYPE_SERVCO_TO_TECHCO = "ServCo-to-TechCo";
	private static final String TYPE_TECHCO_TO_NETCO = "TechCo-To-NetCo";
	private static final String ITEM_CODE_MRC = "MRC";
	private static final String ITEM_CODE_NRC = "NRC";
	private static final String PAID_TYPE_M = "M";
	private static final String PAID_TYPE_O = "O";
	private static final String CODE_CAT_DUE_DATE_DELAY = "dueDateDelay";
	private int dueDateDelayDay = 30;
	private static final String FILTER_CODE_UNIT_COST_CHARGE_TOLERANCE = "Tolerance";
	private BigDecimal unitCostChargeTolerance = new BigDecimal("0.0001");
	private static final String FILTER_CODE_DEFAULT_FUNCTIONAL_VERIFIER = "DefSoISV";
	private static final String FILTER_CODE_DEFAULT_CN_VERIFIER = "DefSoISVC";
	private String defaultFunctionalVerifier = "";
	private String defaultCnVerifier = "";

	private static int DEFAULT_DECIMAL_PLACES = 2;
//	private static String E11_ASSET_MGMT_GL_CODE = "";

	private static final String BASE_CURRENCY_USD = "USD";
	private Set<String> usdBaseCompanySet = new HashSet<String>();

	private Map<String, InsightRefVATCode> taxCodeMap = null;
	private Map<Integer, InsightPcCostItem> costItemMap = null;
//	private Map<String, String> isTrxCodeMap = null;
	private Map<String, String> companyCodeMap = new HashMap<String, String>();

	private Map<String, Integer> signedCoMap;
	private Set<String> vendorSet;
	private Set<String> companyPayMethodSet;
	private Set<String> currencySet;
	private Map<String, InsightRefVATCode> taxesCodeMap1;
	private Map<Integer, List<InsightRefVATCode>> taxesCodeMap2;
	private static final String PROCESS_STATE_IMPORT_COMPLETE = "IMPORT_COMPLETE";
	private static final String PROCESS_STATE_VALIDATE_FAILURE = "VALIDATE_FAILURE";
	private static final String INVOICE_ROLE_CN_VERIFIER = "CN Verifier";
	private static final String INVOICE_ROLE_FUNCTIONAL_VERIFIER = "Functional Verifier";
	private static final String INVOICE_ROLE_PAYMENT_PROCESSOR = "Payment Processor";
	private static final String INVOICE_ROLE_VOUCHER_PROCESSOR = "Voucher Processor";

	final InvoiceSettlementMapper isMapper;
	final IsSvcClient isSvcClient;
	final VendorSvcClient vendorSvcClient;
	final APInvGrpSvcClient aPInvGrpSvcClient;
	final APInvGroupService aPInvGroupService;
	final PurchaseRequestMapper prMapper;
	final CostItemMapper ciMapper;
	final CurrencySvcClient currencySvcClient;

	public IsServiceImpl(InvoiceSettlementMapper isMapper, IsSvcClient isSvcClient, VendorSvcClient vendorSvcClient, APInvGrpSvcClient aPInvGrpSvcClient, APInvGroupService aPInvGroupService, PurchaseRequestMapper prMapper, CostItemMapper ciMapper, CurrencySvcClient currencySvcClient) {
		this.isMapper = isMapper;
		this.isSvcClient = isSvcClient;
		this.vendorSvcClient = vendorSvcClient;
		this.aPInvGrpSvcClient = aPInvGrpSvcClient;
		this.aPInvGroupService = aPInvGroupService;
		this.prMapper = prMapper;
		this.ciMapper = ciMapper;
		this.currencySvcClient = currencySvcClient;
	}

	@Override
	public void batchHandshake() {
		logger.info("========== batchHandshake ==========");
		try {
			String mode = isMapper.getGenericCodeDescription(CODE_TYPE_SYS_DEFAULT, CODE_CAT_HDSHK_MODE);
			if (mode != null && !"".equals(mode.trim()))
				hdshkMode = mode.trim();
		}
		catch(Exception e) {
		}
		if (HDSHK_MODE_INSTANT.equals(hdshkMode))
			return;
		List<InsightIsApinpchg> unprocessedlist = isMapper.getUnprocessed();
		if (unprocessedlist != null && unprocessedlist.size() > 0) {
			for (InsightIsApinpchg apinpchg : unprocessedlist) {
				List<InsightIsApinpchg> processedlist = isMapper.checkProcessed(apinpchg.getIsid(), apinpchg.getIdentifier());
				if (processedlist != null && processedlist.size() > 0)
					continue;
				handshake(apinpchg.getIsid().toString());
			}
		}
	}

	@Override
	public boolean handshake(String isid) {
		logger.info("---------- handshake isid: [" + isid + "] ----------");
		if (usdBaseCompanySet == null || usdBaseCompanySet.size() == 0) {
			logger.info("---------- usdBaseCompanySet is NULL OR size is 0 ----------");
			usdBaseCompanySet = new HashSet<String>();
			try {
				List<EpicorCurrency> baseCurrencyList = currencySvcClient.getAllBaseCurrency();
				if (baseCurrencyList == null)
					logger.debug(".......... baseCurrencyList is NULL ..........");
				else
					logger.debug(".......... baseCurrencyList size: " + baseCurrencyList.size() + " ..........");
				for (EpicorCurrency curr : baseCurrencyList) {
					if (BASE_CURRENCY_USD.equals(curr.getCode())) {
						usdBaseCompanySet.add(curr.getCompany());
						logger.debug(".......... USD based company: " + curr.getCompany() + " ..........");
					}
				}
			}
			catch(Exception e) {
			}
		}
		else {
			for (String s : usdBaseCompanySet)
				logger.info("---------- usdBaseCompany [" + s + "] ----------");
		}
		generalDecimals = 2;
		try {
			String way = isMapper.getGenericCodeDescription(CODE_TYPE_SYS_DEFAULT, CODE_CAT_HANDSHAKE_WAY);
			if (way != null && !"".equals(way.trim()))
				handshakeWay = way;
		}
		catch(Exception e) {
		}
		try {
			String lineType = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_LINE_TYPE_MISC);
			if (lineType != null && !"".equals(lineType.trim()))
				lineTypeMiscellaneousBilling = lineType;
		}
		catch(Exception e) {
		}
		try {
			String lineType = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_LINE_TYPE_ASS);
			if (lineType != null && !"".equals(lineType.trim()))
				lineTypeAsset = lineType;
		}
		catch(Exception e) {
		}
		try {
			String glcode = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_ASSET_MGT);
			if (glcode != null && !"".equals(glcode.trim()))
				assetGlcode = glcode;
		}
		catch(Exception e) {
		}
		try {
			fixAssetCoCodes = new HashSet<String>();
			List<InsightGenericCode> codes = isMapper.getGenericCode3(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_FIX_ASSET_CO_ENTITIES);
			if (codes != null) {
				for (InsightGenericCode code : codes) {
					if (code != null && code.getCodeValue() != null && !"".equals(code.getCodeValue().trim())) {
						List<String> coCodes = isMapper.getCoCodes(code.getCodeValue().trim());
						if (coCodes != null) {
							for (String coCode : coCodes)
								fixAssetCoCodes.add(coCode);
						}
					}
				}
			}
			List<InsightGenericCode> codes2 = isMapper.getGenericCode3(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_FIX_ASSET_CO_CODE);
			if (codes2 != null) {
				for (InsightGenericCode code2 : codes2) {
					if (code2 != null && code2.getCodeValue() != null && !"".equals(code2.getCodeValue().trim()))
						fixAssetCoCodes.add(code2.getCodeValue());
				}
			}
		}
		catch(Exception e) {
		}
		try {
			String prefix = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_VOICE);
			if (prefix != null && !"".equals(prefix.trim()))
				voiceGroupIdPrefix = prefix;
		}
		catch(Exception e) {
		}
		try {
			String prefix = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_NORMAL);
			if (prefix != null && !"".equals(prefix.trim()))
				normalGroupIdPrefix = prefix;
		}
		catch(Exception e) {
		}
		try {
			String format = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_DATEFORMAT);
			if (format != null && !"".equals(format.trim()))
				groupDateFormatStr = format;
		}
		catch(Exception e) {
		}
		List<InsightIsApinpchg> list = isMapper.getIsApinpchg(isid);
		if (list != null && list.size() > 0) {
			List<InsightIsApinpchg> headerList = new ArrayList<InsightIsApinpchg>();
			InsightIsApinpchg first = list.get(0);
			String identifier = first.getIdentifier();
			for (InsightIsApinpchg apinpchg : list) {
				if (apinpchg.getIdentifier().equals(identifier))
					headerList.add(0, apinpchg);
				else
					break;
			}
			logger.debug("size: " + headerList.size());
			List<InsightIsApinpcdt> detailList = isMapper.getIsApinpcdt(identifier);
			String companyId = "";
			boolean voice = false;
			int count = isMapper.isVoiceIS(isid);
			if (count > 0)
				voice = true;
			String isBatchSize = isMapper.getIsBatchSize();
			if (isBatchSize != null) {
				try {
					LINE_ITEMS_BATCH_SIZE = Integer.valueOf(isBatchSize);
				}
				catch (NumberFormatException nfe) {
				}
			}
			boolean hasError = false;
			for (InsightIsApinpchg header : headerList) {
				isMapper.logStartHandshake("START", header.getId());
				logger.debug(header.toString());
				List<InsightIsApinpcdt> details = new ArrayList<InsightIsApinpcdt>();
				for (InsightIsApinpcdt apinpcdt : detailList) {
					if (apinpcdt.getTrxCtrlNum().equals(header.getTrxCtrlNum()))
						details.add(apinpcdt);
				}
				logger.debug(header.getTrxCtrlNum() + " - details size: " + details.size());
				companyId = header.getCompanyCode();
				EpicorAPInvoiceHeader request = convert(header);
				request.setGroupID(GROUP_ID_STAGING);
				if (header.getIdentifier().startsWith("Net")) {
					if (request.getDebitMemo())
						request.setTranDocTypeID(DOCUMENT_TYPE_DEBIT_MEMO_NETCO);
					else
						request.setTranDocTypeID(DOCUMENT_TYPE_NETCO);
				}
				else if (header.getIdentifier().startsWith("Serv")) {
					if (request.getDebitMemo())
						request.setTranDocTypeID(DOCUMENT_TYPE_DEBIT_MEMO_SERVCO);
					else
						request.setTranDocTypeID(DOCUMENT_TYPE_SERVCO);
				}
				else if (header.getIdentifier().startsWith("Tech")) {
					if (request.getDebitMemo())
						request.setTranDocTypeID(DOCUMENT_TYPE_DEBIT_MEMO_TECHCO);
					else
						request.setTranDocTypeID(DOCUMENT_TYPE_TECHCO);
				}
				else if (voice) {
					if (request.getDebitMemo())
						request.setTranDocTypeID(DOCUMENT_TYPE_DEBIT_MEMO_VOICE);
					else
						request.setTranDocTypeID(DOCUMENT_TYPE_VOICE);
				}
				logger.debug("TranDocTypeID: [" + request.getTranDocTypeID() + "], identifier: [" + header.getIdentifier() + "], debitMemo: [" + request.getDebitMemo() + "]");
				EpicorAPInvoiceHeader response = null;
				try {
					response = isSvcClient.createAPInvoiceHeader(companyId, request);
				}
				catch (ResponseStatusException rse) {
					String msg = "Failed to create AP Invoice Header";
					logger.error(msg, rse);
					isMapper.logEvent(isid, msg);
					hasError = true;
					continue;
				}
				if (response == null) {
					isMapper.logEvent(isid, "Handshake Error - createAPInvoiceHeader failed");
					hasError = true;
					continue;
				}
				if (response != null && (response.getLegalNumber() == null || "".equals(response.getLegalNumber().trim()))) {
					EpicorLegalNumRequest lnRequest = convert(response);
					EpicorAPInvoiceGetLegalNumberOptsResponse optsResponse = isSvcClient.getLegalNumberOpts(companyId, lnRequest);
					logger.debug("getLegalNumberOpts");
					if (optsResponse != null && optsResponse.getParameters() != null && optsResponse.getParameters().getDs() != null && optsResponse.getParameters().getDs().getLegalNumGenOpts() != null && optsResponse.getParameters().getDs().getLegalNumGenOpts().size() > 0) {
						EpicorLegalNumDsIn ds = new EpicorLegalNumDsIn();
						ds.setLegalNumGenOpts(new ArrayList<EpicorLegalNumGenOpts>());
						ds.getLegalNumGenOpts().add(optsResponse.getParameters().getDs().getLegalNumGenOpts().get(0));
						lnRequest.setDs(ds);
						EpicorLegalNumResponse lnResponse = null;
						try {
							lnResponse = isSvcClient.assignLegalNumber(companyId, lnRequest);
						}
						catch (ResponseStatusException rse) {
							String msg = "Failed to assign Legal Number";
							logger.error(msg, rse);
							isMapper.logEvent(isid, msg);
							hasError = true;
							continue;
						}
						if (lnResponse == null) {
							isMapper.logEvent(isid, "Handshake Error - assignLegalNumber failed");
							hasError = true;
							continue;
						}
						logger.debug("handshake - assignLegalNumber");
						if (lnResponse != null && lnResponse.getParameters() != null && lnResponse.getParameters().getDs() != null && lnResponse.getParameters().getDs().getAPInvHed() != null && lnResponse.getParameters().getDs().getAPInvHed().size() > 0) {
							String legalNumber = lnResponse.getParameters().getDs().getAPInvHed().get(0).getLegalNumber();
							logger.debug("Legal Number: [" + legalNumber + "]");
							isMapper.updateLegalNumber(legalNumber, "LEGAL_NUMBER", header.getId());
							if (response.getDebitMemo())
								isMapper.updateDebitMemoNum(legalNumber, header.getVoucherId());
							else
								isMapper.updateVoucherNum(legalNumber, header.getVoucherId());
							response.setLegalNumber(legalNumber);
						}
						else {
							logger.debug("handshake - assignLegalNumber having problem");
							isMapper.logEvent(isid, "Handshake Error - assignLegalNumber having problem");
							hasError = true;
							continue;
						}
					}
					else {
						isMapper.logEvent(isid, "Handshake Error - No LegalNumberOpts created");
						hasError = true;
						continue;
					}
/*
					if (voice && !response.getDebitMemo()) {
						response.setTranDocTypeID(DOCUMENT_TYPE_VOICE);
						EpicorAPInvoiceHeader request2 = new EpicorAPInvoiceHeader();
						request2.setCompany(response.getCompany());
						request2.setInvoiceNum(response.getInvoiceNum());
						request2.setVendorNum(response.getVendorNum());
						request2.setTranDocTypeID(response.getTranDocTypeID());
						request2.setDebitMemo(response.getDebitMemo());
						try {
							isSvcClient.updateAPInvoiceHeader(companyId, request2);
						}
						catch (ResponseStatusException rse) {
							String msg = "Failed to update AP Invoice Header (voice)";
							logger.error(msg, rse);
							isMapper.logEvent(isid, msg);
							return false;
						}
					}
*/
					logger.debug("handshake - b4 details [size: " + (details == null ? "NULL" : details.size()) + "]");
					if (details != null && details.size() > 0) {
/*
						if (HANDSHAKE_WAY_APINVOICES.equals(handshakeWay)) {
							int times = details.size() / LINE_ITEMS_BATCH_SIZE + (details.size() % LINE_ITEMS_BATCH_SIZE == 0 ? 0 : 1);
							response.setChangeDate(null);
							for (int i = 1; i <= times; i ++) {
								response.setAPInvDtls(convert(response, details, i));
								try {
									isSvcClient.createAPInvoiceDetails(companyId, response);
								}
								catch (ResponseStatusException rse) {
									String msg = "Failed to create AP Invoice Details (" + i + " out of " + times + ")";
									logger.error(msg, rse);
									isMapper.logEvent(isid, msg);
									return false;
								}
								isMapper.logApinpchg("DETAILS " + i + "-" + times, header.getId());
								logger.debug("createAPInvoiceDetails finished " + i + " out of " + times);
							}
							EpicorAPInvoiceGetByIDResponse getByIDResponse = isSvcClient.getAPInvoiceByID(companyId, response.getVendorNum(), response.getInvoiceNum());
							logger.debug("getAPInvoiceByID finished");
							if (getByIDResponse != null && getByIDResponse.getReturnObj() != null && getByIDResponse.getReturnObj().getAPInvExpTGLC() != null) {
								response.setAPInvDtls(convert(response, details, -1));
								for (EpicorAPInvoiceExpTGLC tglc : getByIDResponse.getReturnObj().getAPInvExpTGLC()) {
									for (EpicorAPInvoiceDetail detail : response.getAPInvDtls()) {
										if (tglc.getInvoiceLine().intValue() == detail.getInvoiceLine().intValue()) {
											String glcode = detail.getGLAccount();
											if (glcode != null) {
//												String coa = isMapper.getDefaultCoa();
//												if (coa != null && coa.length() > 0)
//													DEFAULT_COA = coa;
												String starting = isMapper.getDefaultStarting();
												if (starting != null && starting.length() > 0)
													DEFAULT_STARTING = starting.split(",");
												glcode = formatGlcode(glcode, DEFAULT_STARTING);
//												glcode = formatGlcode(glcode, DEFAULT_COA, DEFAULT_STARTING);
//												glcode = glcode.replace('-', '|');
											}
											tglc.setGLAccount(glcode);
											try {
												EpicorAPInvoiceExpTGLC tglcResponse = isSvcClient.createAPInvoiceExpTGLC(companyId, tglc);
											}
											catch (ResponseStatusException rse) {
												String msg = "(Line " + detail.getInvoiceLine() + ") failed to save GL code [" + glcode + "]";
												logger.error(msg, rse);
												isMapper.logEvent(isid, msg);
												return false;
											}
											logger.debug("createAPInvoiceExpTGLC for invoice line " + tglc.getInvoiceLine());
											break;
										}
									}
								}
								isMapper.logApinpchg("GL_ACCOUNT", header.getId());
							}
						}
*/
						if (HANDSHAKE_WAY_UPDATEMASTER.equals(handshakeWay)) {
							response.setChangeDate(null);
							List<EpicorAPInvoiceExpTGLC> tglcList = new ArrayList<EpicorAPInvoiceExpTGLC>(); 
							boolean APInvDtlError = false;
							for (int i = 0; i < details.size(); i ++) {
								InsightIsApinpcdt detail = details.get(i);
								EpicorAPInvoiceDetail det = convert(response, detail, i + 1);
								det.setRowMod("A");
								EpicorUpdateMasterRequest req = new EpicorUpdateMasterRequest();
								req.setDs(new EpicorUpdateMasterDs());
								req.getDs().setAPInvDtl(new ArrayList<EpicorAPInvoiceDetail>());
								req.getDs().getAPInvDtl().add(det);
								req.setCGroupID(GROUP_ID_STAGING);
								req.setCTableName("APInvDtl");
								req.setRunChkCPay(true);
								req.setRunChkBankRef(false);
								req.setRunChkRevChrg(true);
								req.setSuppressUserPrompts(false);
//								response.setAPInvDtls();
								try {
									EpicorUpdateMasterResponse res = isSvcClient.updateMaster(companyId, req);
									if (res != null && res.getParameters() != null && res.getParameters().getDs() != null && res.getParameters().getDs().getAPInvExpTGLC() != null && res.getParameters().getDs().getAPInvExpTGLC().size() > 0) {
										String glcode = det.getGLAccount();
										if (lineTypeMiscellaneousBilling.equals(det.getLineType())) {
											if (glcode != null) {
												String starting = isMapper.getDefaultStarting();
												if (starting != null && starting.length() > 0)
													DEFAULT_STARTING = starting.split(",");
												glcode = formatGlcode(glcode, DEFAULT_STARTING);
											}
										}
										else if (!lineTypeAsset.equals("") && !assetGlcode.equals("") && lineTypeAsset.equals(det.getLineType()))
											glcode = assetGlcode;
										EpicorAPInvoiceExpTGLC tglc = res.getParameters().getDs().getAPInvExpTGLC().get(0); 
										tglc.setGLAccount(glcode);
										tglcList.add(tglc);
									}
								}
								catch (ResponseStatusException rse) {
									String msg = "Failed to create AP Invoice Details (AP Invoice - line " + det.getInvoiceLine() + ")";
									logger.error(msg, rse);
									isMapper.logEvent(isid, msg);
									APInvDtlError = true;
									break;
								}
								logger.debug("createAPInvoiceDetails finished " + det.getInvoiceLine());
							}
							if (APInvDtlError) {
								hasError = true;
								continue;
							}
							isMapper.logApinpchg("DETAILS", header.getId());
							for (EpicorAPInvoiceExpTGLC tglc : tglcList) {
								tglc.setRowMod("U");
								EpicorUpdateMasterRequest req = new EpicorUpdateMasterRequest();
								req.setDs(new EpicorUpdateMasterDs());
								req.getDs().setAPInvExpTGLC(new ArrayList<EpicorAPInvoiceExpTGLC>());
								req.getDs().getAPInvExpTGLC().add(tglc);
								req.getDs().setAPInvExp(new ArrayList<EpicorAPInvoiceExp>());
								EpicorAPInvoiceExp exp = new EpicorAPInvoiceExp();
								exp.setCompany(tglc.getCompany());
								exp.setVendorNum(tglc.getVendorNum());
								exp.setInvoiceNum(tglc.getInvoiceNum());
								exp.setInvoiceLine(tglc.getInvoiceLine());
								exp.setInvExpSeq(tglc.getInvExpSeq());
								exp.setGroupID(tglc.getGroupID());
								req.getDs().getAPInvExp().add(exp);
								req.setCGroupID(GROUP_ID_STAGING);
								req.setCTableName("APInvExpTGLC");
								req.setRunChkCPay(false);
								req.setRunChkBankRef(false);
								req.setRunChkRevChrg(false);
								req.setSuppressUserPrompts(false);
								try {
									isSvcClient.updateMaster(companyId, req);
								}
								catch (ResponseStatusException rse) {
									hasError = true;
									String msg = "(AP Invoice - line " + tglc.getInvoiceLine() + ") failed to save GL code [" + tglc.getGLAccount() + "] (CIID:" + findCIID(details, tglc.getInvoiceLine()) + ")";
									logger.error(msg, rse);
									isMapper.logEvent(isid, msg);
//									return false;
								}
								logger.debug("createAPInvoiceExpTGLC for invoice line " + tglc.getInvoiceLine());
							}
							isMapper.logApinpchg("GL_ACCOUNT", header.getId());
						}
/*
						EpicorAPInvoiceGetByIDResponse temp = isSvcClient.getAPInvoiceByID(response.getCompany(), response.getVendorNum(), response.getInvoiceNum());
//						if (temp != null && temp.getReturnObj() != null && temp.getReturnObj().getAPInvHed() != null && temp.getReturnObj().getAPInvHed().size() > 0) {
//							if (!request.getCurrencyCode().equals(temp.getReturnObj().getAPInvHed().get(0).getCurrencyCode())) {
//								logger.error("currency: [" + temp.getReturnObj().getAPInvHed().get(0).getCurrencyCode() + "]");
								EpicorAPInvoiceHeader request3 = new EpicorAPInvoiceHeader();
								request3.setCurrencyCode(request.getCurrencyCode());
								request3.setCompany(response.getCompany());
								request3.setInvoiceNum(response.getInvoiceNum());
								request3.setVendorNum(response.getVendorNum());
								request3.setTranDocTypeID(response.getTranDocTypeID());
								request3.setDebitMemo(response.getDebitMemo());
//								request3.setScrDocInvoiceVendorAmt(request.getScrDocInvoiceVendorAmt());
//								request3.setScrInvoiceVendorAmt(request.getScrDocInvoiceVendorAmt());
								request3.setReadyToCalc(true);
								try {
									isSvcClient.updateAPInvoiceHeader(companyId, request3);
								}
								catch (ResponseStatusException rse) {
									String msg = "Failed to update AP Invoice Header (currency)";
									logger.error(msg, rse);
									isMapper.logEvent(isid, msg);
									return false;
								}
//							}
//						}
*/
						boolean hasTax = false;
						for (int i = 0; i < details.size(); i ++) {
							InsightIsApinpcdt apinpcdt = details.get(i);
							if (apinpcdt.getAmtTax().doubleValue() != 0.0) {
								hasTax = true;
								EpicorAPInvoiceDetail d = convertForUpdate(response.getCompany(), response.getVendorNum(), response.getInvoiceNum(), i + 1, apinpcdt);
								try {
									isSvcClient.updateAPInvoiceDetails(companyId, d);
									logger.debug("updateAPInvoiceDetails for invoice line " + d.getInvoiceLine());
								}
								catch (ResponseStatusException rse) {
									String msg = "(AP Invoice - line " + d.getInvoiceLine() + ") failed to update AP Invoice Details";
									logger.error(msg, rse);
									isMapper.logEvent(isid, msg);
									hasError = true;
									continue;
								}
							}
						}
						if (hasTax)
							isMapper.logApinpchg("TAX", header.getId());
						else
							isMapper.logApinpchg("NO TAX", header.getId());
					}
				}
				else {
//					isMapper.logEvent(isid, "Handshake Error - unable to handshake (" + response.getLegalNumber() + " already exists)");
					isMapper.logEvent(isid, "Handshake Warning - unable to handshake (" + response.getLegalNumber() + " already exists)");
//					return false;
					hasError = true;
					continue;
				}
				isMapper.logApinpchg("CREATED", header.getId());
			}
			logger.debug("All invoices created");
			if (hasError)
				return false;
			for (InsightIsApinpchg header : headerList) {
				DateTimeFormatter dtf = DateTimeFormatter.ofPattern(groupDateFormatStr);
				LocalDateTime now = LocalDateTime.now();
				final String targetGroupId = createTargetGroupId(voice, dtf.format(now));
				List<EpicorAPInvoiceHeader> apInvHeds = isSvcClient.getListByGroupIDAndInvoiceNum(header.getCompanyCode(), GROUP_ID_STAGING, header.getDocCtrlNum());
				logger.debug("{}", apInvHeds);
				isMapper.logApinpchg("GET LIST", header.getId());
				EpicorAPInvoiceHeader targetAPInvHed =
						apInvHeds.stream()
								.filter(apInvoiceAPInvHed ->
										StringUtils.equals(apInvoiceAPInvHed.getInvoiceNum(), header.getDocCtrlNum()) && apInvoiceAPInvHed.getVendorNum().intValue() == header.getVendorNum().intValue())
								.findFirst()
								.orElseThrow(ApException::new);
				logger.debug("{}", targetAPInvHed);
				aPInvGroupService.createIfNotExist(header.getCompanyCode(), targetGroupId);
				logger.debug("createIfNotExist called");
				EpicorTransferAPInvoicesDs ds = isSvcClient.getAPInvHedTransferList(header.getCompanyCode(), targetAPInvHed, GROUP_ID_STAGING);
				logger.debug("{}", ds);
				isMapper.logApinpchg("TRANSFER LIST", header.getId());
				EpicorAPInvHedTransfer targetTransfer =
						ds.getAPInvHedTransferList().stream()
								.filter(apInvoiceAPInvHed ->
										StringUtils.equals(apInvoiceAPInvHed.getInvoiceNum(), header.getDocCtrlNum()) && apInvoiceAPInvHed.getVendorNum().intValue() == header.getVendorNum().intValue())
								.findFirst()
								.orElseThrow(ApException::new);
				logger.debug("{}", targetTransfer);
				targetTransfer.setSelectedForAction(true);
				targetTransfer.setRowMod("U");
				try {
					isSvcClient.transferApInvoices(header.getCompanyCode(), ds, GROUP_ID_STAGING, targetGroupId);
				}
				catch (ResponseStatusException rse) {
					String msg = "Failed to transfer Ap Invoices [target group: " + targetGroupId + "]";
					logger.error(msg, rse);
					isMapper.logEvent(isid, msg);
					return false;
				}
				logger.debug("transferApInvoices called");
				isMapper.logApinpchg("TRANSFERRED", header.getId());
				try {
					UnlockGroupRequest req = new UnlockGroupRequest();
					req.setInGroupID(targetGroupId);
					aPInvGrpSvcClient.unlockGroup(companyId, req);
				}
				catch (ResponseStatusException rse) {
					String msg = "Failed to unlock group [group: " + targetGroupId + "]";
					logger.error(msg, rse);
					isMapper.logEvent(isid, msg);
					return false;
				}
				logger.debug("unlockGroup called");
				isMapper.logApinpchg("DONE", header.getId());
			}
		}
		return true;
	}

	private String createTargetGroupId(boolean isVoice, String dateStr) {
		String targetGroupId = "";
		if (isVoice)
			targetGroupId = voiceGroupIdPrefix;
		else
			targetGroupId = normalGroupIdPrefix;
		if (targetGroupId.length() + dateStr.length() <= 8)
			targetGroupId = targetGroupId + dateStr;
		else {
			if (targetGroupId.length() > 8)
				targetGroupId = targetGroupId.substring(0, 8);
			else
				targetGroupId = targetGroupId + dateStr.substring(dateStr.length() - (8 - targetGroupId.length()));
		}
		return targetGroupId;
	}

	@Override
	public boolean delete(String companyId, String invoiceNum, String vendorCode, String reason) {
		List<EpicorVendor> vendors = vendorSvcClient.listByVendorId(companyId, vendorCode);
		if (vendors != null && vendors.size() > 0) {
			EpicorAPInvoiceGetByIDResponse getByIDResponse = isSvcClient.getAPInvoiceByID(companyId, vendors.get(0).getVendorNum(), invoiceNum);
			if (getByIDResponse != null && getByIDResponse.getReturnObj() != null && getByIDResponse.getReturnObj().getAPInvHed() != null && getByIDResponse.getReturnObj().getAPInvHed().size() == 1 && getByIDResponse.getReturnObj().getAPInvDtl() != null) {
				EpicorAPInvoiceHeader h = getByIDResponse.getReturnObj().getAPInvHed().get(0);
				if (h.getPosted())
					return false;
				for (EpicorAPInvoiceDetail d : getByIDResponse.getReturnObj().getAPInvDtl()) {
					EpicorAPInvoiceDetail detail = new EpicorAPInvoiceDetail();
					detail.setCompany(d.getCompany());
					detail.setVendorNumVendorID(d.getVendorNumVendorID());
					detail.setInvoiceNum(d.getInvoiceNum());
					detail.setInvoiceLine(d.getInvoiceLine());
					detail.setDescription(d.getDescription());
					detail.setVendorQty(d.getVendorQty());
					detail.setOurQty(d.getOurQty());
					detail.setPartNum(d.getPartNum());
					detail.setScrDocExtCost(d.getScrDocExtCost());
					detail.setGroupID(d.getGroupID());
					detail.setVendorNum(d.getVendorNum());
					detail.setRowMod(ROW_MOD_DELETE);
					isSvcClient.createAPInvoiceDetail(companyId, detail);
				}
				EpicorAPInvoiceHeader header = new EpicorAPInvoiceHeader();
				header.setCompany(h.getCompany());
				header.setGroupID(h.getGroupID());
				header.setInvoiceNum(h.getInvoiceNum());
				header.setVendorNum(h.getVendorNum());
				header.setRowMod(ROW_MOD_DELETE);
				EpicorVoidLegalNumberRequest vLegNum = new EpicorVoidLegalNumberRequest();
				vLegNum.setIpInvoiceNum(header.getInvoiceNum());
				vLegNum.setIpVendorNum(h.getVendorNum());
				vLegNum.setIpVoidedReason(reason);
				isSvcClient.voidLegalNumber(header.getCompany(), vLegNum);
				try {
					isSvcClient.createAPInvoiceHeader(header.getCompany(), header);
				}
				catch (ResponseStatusException rse) {
					// must have error returned
					logger.debug("deleted for " + companyId + " " + invoiceNum + "(" + reason + ")");
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean unlockGroup(String companyId, String groupid) {
		logger.info("========== unlockGroup (companyId: " + companyId + ", groupid: " + groupid + ") ==========");
		UnlockGroupRequest req = new UnlockGroupRequest();
		req.setInGroupID(groupid);
		aPInvGrpSvcClient.unlockGroup(companyId, req);
		return true;
	}

	@Override
	public List<String> apInvGrpSvcList(String companyId) {
		List<String> outList = null;
		APInvGrpSvcListResponse res = aPInvGrpSvcClient.apInvGrpSvcList(companyId);
		if (res == null)
			logger.debug("response is null");
		else {
			List<APInvGrpSvcListValue> value = res.getValue();
			if (value == null)
				logger.debug("value is null");
			else {
				outList = new ArrayList<String>();
				for (APInvGrpSvcListValue v : value) {
					logger.debug("company: " + v.getCompany());
					logger.debug("groupID: " + v.getGroupID());
					outList.add(v.getGroupID());
				}
			}
		}
		return outList;
	}

	@Override
	public void createIS(String serviceorder, Date execDate) {
		logger.debug ("createIS - serviceorder: [" + serviceorder + "], execDate: [" + execDate + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		List<InsightInterCoServOrder> list = isMapper.getReadyList();
		if (list != null && list.size() > 0) {
			logger.debug ("list size - " + list.size());
			for (InsightInterCoServOrder servOrder : list) {
				List<InsightPcReceipts> receipts = ciMapper.getReceiptsByReqID(servOrder.getNewReqId());
				if (receipts != null && receipts.size() > 0) {
					logger.debug ("receipts size - " + receipts.size());
					for (InsightPcReceipts receipt : receipts) {
						InsightInterCoServOrderCreateIs createIs = new InsightInterCoServOrderCreateIs();
						createIs.setInterCoServOrderId(servOrder.getId());
						createIs.setInterCoServOrderType(servOrder.getType());
						createIs.setReqId(servOrder.getNewReqId());
						createIs.setCostItemId(receipt.getCostItemId());
						createIs.setReceiptId(receipt.getId());
						isMapper.insertInterCoServOrderCreateIs(createIs);
					}
				}
				isMapper.logTblInterCoServOrder(STATE_RECORDS_CREATED, "Pre-IS records created", null, servOrder.getId());
			}
		}
		processCreateIS(serviceorder, execDate);
	}

	@Override
	public void createV2IS(String serviceorder) {
		logger.debug ("createV2IS - serviceorder: [" + serviceorder + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		try {
			String day = isMapper.getGenericCodeDescription(CODE_TYPE_SYS_DEFAULT, CODE_CAT_DUE_DATE_DELAY);
			if (day != null && !"".equals(day.trim()))
				dueDateDelayDay = Integer.parseInt(day);
		}
		catch(Exception e) {
		}
		try {
			String tolerance = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_UNIT_COST_CHARGE_TOLERANCE);
			if (tolerance != null && !"".equals(tolerance.trim()))
				unitCostChargeTolerance = new BigDecimal(tolerance);
		}
		catch(Exception e) {
		}
		try {
			String verifier = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_DEFAULT_FUNCTIONAL_VERIFIER);
			if (verifier != null && !"".equals(verifier.trim()))
				defaultFunctionalVerifier = verifier;
		}
		catch(Exception e) {
		}
		try {
			String verifier = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_DEFAULT_CN_VERIFIER);
			if (verifier != null && !"".equals(verifier.trim()))
				defaultCnVerifier = verifier;
		}
		catch(Exception e) {
		}
		Date now = new Date();
		String identifier = serviceorder + "-" + new SimpleDateFormat("yyyyMMddHHmmss").format(now);
		List<InsightInterCoInvcCreditRpt> mappingList = isMapper.getMappingList();
		Set<String> errorCreateIsSet = new HashSet<String>();
		if (mappingList != null && mappingList.size() > 0) {
			logger.debug ("mappingList size - " + mappingList.size());
			Integer oldSalesId = null;
			Integer oldYear = null;
			Integer oldMonth = null;
			Integer oldNewReqId = null;
			List<InsightInterCoInvcCreditRpt> input = new ArrayList<InsightInterCoInvcCreditRpt>();
			for (InsightInterCoInvcCreditRpt rpt : mappingList) {
				if (rpt.getSalesId() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (sales id)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
				}
				else if (rpt.getYear() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (year)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
				}
				else if (rpt.getMonth() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (month)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
				}
				else if (rpt.getInterCoServOrderId() == null && rpt.getInterCoNetCoServOrderId() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Service order record not found", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
				}
				else if (rpt.getNewReqId() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Service order record invalid", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
				}
				else {
					if (oldSalesId != null && oldYear != null && oldMonth != null && (oldSalesId.intValue() != rpt.getSalesId().intValue() || oldYear.intValue() != rpt.getYear().intValue() || oldMonth.intValue() != rpt.getMonth().intValue())) {
						logger.debug ("1. oldSalesId: " + oldSalesId + ", oldYear: " + oldYear + ", oldMonth: " + oldMonth);
						createV2ISNext(serviceorder, identifier, input, oldNewReqId, oldYear, oldMonth, errorCreateIsSet);
						input = new ArrayList<InsightInterCoInvcCreditRpt>();
					}
					input.add(rpt);
					oldSalesId = rpt.getSalesId();
					oldYear = rpt.getYear();
					oldMonth = rpt.getMonth();
					oldNewReqId = rpt.getNewReqId();
				}
			}
			logger.debug ("2. oldSalesId: " + oldSalesId + ", oldYear: " + oldYear + ", oldMonth: " + oldMonth);
			if (oldSalesId != null)
				createV2ISNext(serviceorder, identifier, input, oldNewReqId, oldYear, oldMonth, errorCreateIsSet);
		}
		processV2CreateIS(serviceorder, identifier, errorCreateIsSet);
	}

	private void createV2ISNext(String serviceorder, String identifier, List<InsightInterCoInvcCreditRpt> rptList, Integer newReqId, Integer year, Integer month, Set<String> errorCreateIsSet) {
		List<InsightPcReceipts> receipts = ciMapper.getReceiptsV2ByReqID(newReqId, year * 12 + month);
		for (InsightInterCoInvcCreditRpt rpt : rptList) {
			if (INVC_CREDIT_RPT_TYPE_INVC.equals(rpt.getRptType())) {
				InsightInterCoServOrderCreateIs createIs = new InsightInterCoServOrderCreateIs();
				createIs.setIdentifier(identifier);
				createIs.setInterCoInvcCreditRptId(rpt.getId());
				createIs.setInvcDtlPaidType(rpt.getPaidType());
				createIs.setInvcDtlCharge(rpt.getCharge());
				createIs.setInvcDtlTaxRate(rpt.getTaxRate());
				createIs.setInvcDtlDescription(rpt.getDescription());
				createIs.setInterCoServOrderId(rpt.getInterCoServOrderId());
				createIs.setInterCoNetCoServOrderId(rpt.getInterCoNetCoServOrderId());
				createIs.setInterCoServOrderType(rpt.getInterCoServOrderType());
				if (rpt.isAutoGenNonTax()) {
					boolean found = false;
					if (receipts != null && receipts.size() > 0) {
						logger.debug ("receipts size - " + receipts.size());
						for (InsightPcReceipts receipt : receipts) {
							if (receipt.getUnitCost() != null && rpt.getCharge() != null && receipt.getReceiveQty() != null && (((receipt.getReceiveQty().compareTo(new BigDecimal("1")) == 0 ? receipt.getUnitCost().setScale(2, BigDecimal.ROUND_HALF_UP).compareTo(rpt.getCharge().setScale(2, BigDecimal.ROUND_HALF_UP)) == 0 : rpt.getCharge().subtract(receipt.getUnitCost().multiply(receipt.getReceiveQty())).divide(rpt.getCharge(), 12, BigDecimal.ROUND_HALF_UP).abs().compareTo(unitCostChargeTolerance) < 0) && ITEM_CODE_MRC.equals(receipt.getItemCode()) && PAID_TYPE_M.equals(rpt.getPaidType())) || (receipt.getUnitCost().setScale(2, BigDecimal.ROUND_HALF_UP).compareTo(rpt.getCharge().setScale(2, BigDecimal.ROUND_HALF_UP)) == 0 && ITEM_CODE_NRC.equals(receipt.getItemCode()) && PAID_TYPE_O.equals(rpt.getPaidType())))) {
								createIs.setReqId(rpt.getNewReqId());
								createIs.setCostItemId(receipt.getCostItemId());
								createIs.setReceiptId(receipt.getId());
								found = true;
								receipts.remove(receipt);
								break;
							}
						}
					}
					if (!found) {
						isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "No receiving record matched", null, rpt.getId());
						errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getInvcLegalNo());
						continue;
					}
				}
				isMapper.insertInterCoServOrderCreateIs(createIs);
			}
		}
	}

	@Override
	public void createV2CreditNote(String serviceorder) {
		logger.debug ("createV2CreditNote - serviceorder: [" + serviceorder + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		try {
			String day = isMapper.getGenericCodeDescription(CODE_TYPE_SYS_DEFAULT, CODE_CAT_DUE_DATE_DELAY);
			if (day != null && !"".equals(day.trim()))
				dueDateDelayDay = Integer.parseInt(day);
		}
		catch(Exception e) {
		}
		try {
			String verifier = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_DEFAULT_FUNCTIONAL_VERIFIER);
			if (verifier != null && !"".equals(verifier.trim()))
				defaultFunctionalVerifier = verifier;
		}
		catch(Exception e) {
		}
		try {
			String verifier = isMapper.getGenericCodeValue(CODE_TYPE_IS_CHECK, CODE_CAT_IS_HANDSHAKE, FILTER_CODE_DEFAULT_CN_VERIFIER);
			if (verifier != null && !"".equals(verifier.trim()))
				defaultCnVerifier = verifier;
		}
		catch(Exception e) {
		}
		Date now = new Date();
		String identifier = serviceorder + "-" + new SimpleDateFormat("yyyyMMddHHmmss").format(now);
		List<InsightInterCoInvcCreditRpt> mappingList = isMapper.getCNMappingList();
		Set<String> errorCreateIsSet = new HashSet<String>();
		if (mappingList != null && mappingList.size() > 0) {
			logger.debug ("mappingList size - " + mappingList.size());
			Integer oldSalesId = null;
			String oldCnLegalNo = null;
			Integer oldYear = null;
			Integer oldMonth = null;
			Integer oldNewReqId = null;
			List<InsightInterCoInvcCreditRpt> input = new ArrayList<InsightInterCoInvcCreditRpt>();
			for (InsightInterCoInvcCreditRpt rpt : mappingList) {
				if (rpt.getSalesId() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (sales id)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
				}
				else if (rpt.getCnLegalNo() == null || "".equals(rpt.getCnLegalNo().trim())) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Missed credit note legal number", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
				}
				else if (rpt.getYear() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (year)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
				}
				else if (rpt.getMonth() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Invalid invoice credit report record (month)", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
				}
				else if (rpt.getNewReqId() == null) {
					isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Service order record invalid", null, rpt.getId());
					errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
				}
				else {
					if (oldSalesId != null && oldCnLegalNo != null && oldYear != null && oldMonth != null && (oldSalesId.intValue() != rpt.getSalesId().intValue() || !oldCnLegalNo.trim().equals(rpt.getCnLegalNo().trim()) || oldYear.intValue() != rpt.getYear().intValue() || oldMonth.intValue() != rpt.getMonth().intValue())) {
						logger.debug ("1. oldCnLegalNo: " + oldCnLegalNo);
						createV2CreditNoteNext(serviceorder, identifier, input, oldNewReqId, oldYear, oldMonth, errorCreateIsSet);
						input = new ArrayList<InsightInterCoInvcCreditRpt>();
					}
					input.add(rpt);
					oldCnLegalNo = rpt.getCnLegalNo();
					oldSalesId = rpt.getSalesId();
					oldYear = rpt.getYear();
					oldMonth = rpt.getMonth();
					oldNewReqId = rpt.getNewReqId();
				}
			}
			logger.debug ("2. oldCnLegalNo: " + oldCnLegalNo);
			if (oldCnLegalNo != null)
				createV2CreditNoteNext(serviceorder, identifier, input, oldNewReqId, oldYear, oldMonth, errorCreateIsSet);
		}
		processV2CreateCreditNote(serviceorder, identifier, errorCreateIsSet);
	}

	private void createV2CreditNoteNext(String serviceorder, String identifier, List<InsightInterCoInvcCreditRpt> rptList, Integer newReqId, Integer year, Integer month, Set<String> errorCreateIsSet) {
		List<InsightPcReceipts> receipts = ciMapper.getReceiptsV2ByReqID(newReqId, year * 12 + month);
		for (InsightInterCoInvcCreditRpt rpt : rptList) {
			if (INVC_CREDIT_RPT_TYPE_CN.equals(rpt.getRptType())) {
				InsightInterCoServOrderCreateIs createIs = new InsightInterCoServOrderCreateIs();
				createIs.setIdentifier(identifier);
				createIs.setInterCoInvcCreditRptId(rpt.getId());
				createIs.setInvcDtlPaidType(rpt.getPaidType());
				createIs.setInvcDtlCharge(rpt.getCharge());
				createIs.setInvcDtlTaxRate(rpt.getTaxRate());
				createIs.setInvcDtlDescription(rpt.getDescription());
				createIs.setInterCoServOrderId(rpt.getInterCoServOrderId());
				createIs.setInterCoNetCoServOrderId(rpt.getInterCoNetCoServOrderId());
				createIs.setInterCoServOrderType(rpt.getInterCoServOrderType());
				if (!rpt.isTax()) {
					boolean found = false;
					if (receipts != null && receipts.size() > 0) {
						logger.debug ("receipts size - " + receipts.size());
						for (InsightPcReceipts receipt : receipts) {
							createIs.setReqId(rpt.getNewReqId());
							createIs.setCostItemId(receipt.getCostItemId());
							createIs.setReceiptId(receipt.getId());
							found = true;
							receipts.remove(receipt);
							break;
						}
					}
					if (!found) {
						isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "No receiving record matched", null, rpt.getId());
						errorCreateIsSet.add(rpt.getRegion() + "," + rpt.getCnLegalNo());
						continue;
					}
				}
				isMapper.insertInterCoServOrderCreateIs(createIs);
			}
		}
	}

	@Override
	public void processCreateIS(String serviceorder, Date execDate) {
		logger.debug ("processCreateIS - serviceorder: [" + serviceorder + "], execDate: [" + execDate + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		try {
			String maxInvLine = isMapper.getGenericCodeDescription(CODE_TYPE_SYS_DEFAULT, CODE_CAT_MAX_INV_LINE);
			if (maxInvLine != null && !"".equals(maxInvLine.trim()))
				MAX_LINE_ITEMS_SIZE = Integer.parseInt(maxInvLine);
		}
		catch(Exception e) {
		}
		List<InsightInterCoServOrderCreateIs> processList;
		if (execDate == null)
			processList = isMapper.getProcessList();
		else
			processList = isMapper.getProcessListWithDate(execDate);
		if (processList != null && processList.size() > 0) {
			Map<String, List<InsightInterCoServOrderCreateIs>> map = new HashMap<String, List<InsightInterCoServOrderCreateIs>>();
			for (InsightInterCoServOrderCreateIs createIs : processList) {
//				if (!ITEM_STATUS_ACTIVE.equals(createIs.getItemStatus()))
//					logTblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Cost Item is not active", null, createIs.getId(), createIs.getInterCoServOrderId());
				if (createIs.getReceiveQty().compareTo(new BigDecimal(0)) == 0)
					logTblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Receive Qty 0", null, createIs.getId(), createIs.getInterCoServOrderId());
				else {
					BigDecimal remainingQty = isMapper.getRemainingQuantity(createIs.getReceiptId());
					if ((new BigDecimal(0)).compareTo(remainingQty) >= 0)
						logTblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Remaining Qty not available", null, createIs.getId(), createIs.getInterCoServOrderId());
					else {
						logger.debug ("remainingQty:  [" + remainingQty + "], compareTo: [" + (new BigDecimal(0)).compareTo(remainingQty) + "]");
						createIs.setMatchQty(remainingQty);
						String key = createIs.getInterCoServOrderType() + "," + createIs.getSignedCo() + "," + createIs.getSourceSignedCo() + "," + createIs.getTargetSignedCo() + "," + createIs.getInterCoServOrderType() + "," + createIs.getCurrency() + "," + createIs.getVendorCode();
						List<InsightInterCoServOrderCreateIs> createIslist = map.get(key);
						if (createIslist == null)
							createIslist = new ArrayList<InsightInterCoServOrderCreateIs>();
						createIslist.add(createIs);
						map.put(key, createIslist);
					}
				}
			}
			for (Map.Entry<String,List<InsightInterCoServOrderCreateIs>> entry : map.entrySet()) {
				List<InsightInterCoServOrderCreateIs> createIslist = entry.getValue();
				InsightRefVATCode taxCode = getTaxCodeFromInterCoServOrderTaxMapping(entry.getKey());
				logger.debug("taxCode: " + (taxCode == null ? "NULL" : taxCode.getTaxCode()) + " [" + entry.getKey() + "]");
				List<GenerateIsRequest> requestList = generateIsRequest(createIslist, taxCode);
				if (requestList != null) {
					for (GenerateIsRequest request : requestList) {
						GenerateIsResponse response = generateInvoice(request);
						if (response != null && response.getId() != null) {
							Integer isid = response.getId();
							for (GenerateIsRequestItem item : request.getLineItems()) {
							  if (item.getCreateIsList() != null) {
								isMapper.logTblInterCoServOrder(STATE_AWAITING_FIN_VERIFY, "ISID: " + isid + " Awaiting Fin. Verification", isid, item.getCreateIsList().get(0).getInterCoServOrderId());
								for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList())
									isMapper.logTblInterCoServOrderCreateIs(STATE_AWAITING_FIN_VERIFY, "ISID: " + isid + " Awaiting Fin. Verification", isid, createIs.getId());
							  }
							}
						}
						else {
							for (GenerateIsRequestItem item : request.getLineItems()) {
							  if (item.getCreateIsList() != null) {
								isMapper.logTblInterCoServOrder(STATE_ERROR_CREATE_IS, response.getErrorMsg(), null, item.getCreateIsList().get(0).getInterCoServOrderId());
								for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList())
									isMapper.logTblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, response.getErrorMsg(), null, createIs.getId());
							  }
							}
						}
					}
				}
			}
		}
	}

//	@Override
	public void processV2CreateIS(String serviceorder, String identifier, Set<String> errorCreateIsSet) {
		logger.debug ("processV2CreateIS - serviceorder: [" + serviceorder + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		List<InsightInterCoServOrderCreateIs> processList = isMapper.getProcessV2List(identifier);
		if (processList != null && processList.size() > 0) {
			logger.debug ("processList size - " + processList.size());
			Map<String, List<InsightInterCoServOrderCreateIs>> map = new HashMap<String, List<InsightInterCoServOrderCreateIs>>();
			for (InsightInterCoServOrderCreateIs createIs : processList) {
				if (TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()) && createIs.isAutoGenNonTax()) {
					if (createIs.getReceiveQty().compareTo(new BigDecimal(0)) == 0) {
						createIs.setProcessRemark("Receive Qty 0");
						errorCreateIsSet.add(createIs.getRegion() + "," + createIs.getInvcLegalNo());
					}
					else {
						BigDecimal remainingQty = isMapper.getRemainingQuantity(createIs.getReceiptId());
						if ((new BigDecimal(0)).compareTo(remainingQty) >= 0) {
							createIs.setProcessRemark("Remaining Qty not available");
							errorCreateIsSet.add(createIs.getRegion() + "," + createIs.getInvcLegalNo());
						}
						else
							createIs.setMatchQty(remainingQty);
					}
				}
//				String key = createIs.getInterCoServOrderType() + "," + createIs.getSignedCo() + "," + createIs.getSourceSignedCo() + "," + createIs.getTargetSignedCo() + "," + createIs.getInterCoServOrderType() + "," + createIs.getCurrency() + "," + createIs.getVendorCode() + "," + (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType()) ? createIs.getInvcLegalNo() : createIs.getCnLegalNo());
				String key = createIs.getInterCoServOrderType() + "," + createIs.getSignedCo() + "," + createIs.getInterCoServOrderType() + "," + createIs.getCurrency() + "," + createIs.getVendorCode() + "," + (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType()) ? createIs.getInvcLegalNo() : createIs.getCnLegalNo());
				List<InsightInterCoServOrderCreateIs> createIslist = map.get(key);
				if (createIslist == null)
					createIslist = new ArrayList<InsightInterCoServOrderCreateIs>();
				createIslist.add(createIs);
				map.put(key, createIslist);
			}
			logger.debug ("map size - " + map.size());
			for (Map.Entry<String,List<InsightInterCoServOrderCreateIs>> entry : map.entrySet()) {
				try {
					boolean valid = true;
					List<InsightInterCoServOrderCreateIs> tempCreateIsList = entry.getValue();
					InsightInterCoServOrderTaxConfig taxCode = findSuitableTaxCode(entry.getKey(), tempCreateIsList);
					logger.debug("taxCode: " + (taxCode == null ? "NULL" : taxCode.getTaxCode()) + " [" + entry.getKey() + "]");
					List<InsightInterCoServOrderCreateIs> createIsList = new ArrayList<InsightInterCoServOrderCreateIs>();
					boolean hasTax = false;
					for (InsightInterCoServOrderCreateIs createIs : tempCreateIsList) {
						if (createIs.isAutoGenNonTax() || (createIs.getInvcDtlCharge() != null && createIs.getInvcDtlCharge().compareTo(new BigDecimal (0)) != 0)) {
							createIsList.add(createIs);
							if (errorCreateIsSet.contains(createIs.getRegion() + "," + createIs.getInvcLegalNo()))
								valid = false;
							if (createIs.getProcessRemark() != null && createIs.getProcessRemark().length() > 0)
								valid = false;
							if (createIs.isTax())
								hasTax = true;
						}
						else
							logV2TblInterCoServOrderCreateIs(STATE_WARNING_CREATE_IS, "Skip - Manual or tax with amount 0", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
					}
					if (createIsList.size() > 0) {
						if (valid) {
							if (taxCode == null && hasTax) {
								for (InsightInterCoServOrderCreateIs createIs : createIsList)
									logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Unknown tax line found", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
							}
							else {
								GenerateIsRequest request = generateV2IsRequest(createIsList, taxCode);
								if (request != null) {
									GenerateIsResponse response = generateV2Invoice(request, createIsList.get(0).getInterCoServOrderType(), createIsList.get(0).getRptType());
									if (response != null && response.getId() != null) {
										Integer isid = response.getId();
										for (GenerateIsRequestItem item : request.getLineItems()) {
											if (item.getCreateIsList() != null) {
												for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList()) {
													if (TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()))
														logV2TblInterCoServOrderCreateIs(STATE_AWAITING_FIN_VERIFY, "ISID: " + isid + " " + INVOICE_STATUS_AWAITING_FIN_VERIFICATION, isid, createIs.getId(), createIs.getInterCoInvcCreditRptId());
													else
														logV2TblInterCoServOrderCreateIs(STATE_AWAITING_FOR_MATCHING, "ISID: " + isid + " " + INVOICE_STATUS_AWAITING_FOR_MATCHING, isid, createIs.getId(), createIs.getInterCoInvcCreditRptId());
												}
											}
										}
									}
									else {
										for (GenerateIsRequestItem item : request.getLineItems()) {
											if (item.getCreateIsList() != null) {
												for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList())
													logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, response.getErrorMsg(), null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
											}
										}
									}
								}
							}
						}
						else {
							for (InsightInterCoServOrderCreateIs createIs : createIsList)
								logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, createIs.getProcessRemark(), null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
						}
					}
				}
				catch (Exception e) {
					List<InsightInterCoServOrderCreateIs> createIsList = entry.getValue();
					if (createIsList.size() > 0) {
						isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Unknown Exception", null, createIsList.get(0).getInterCoInvcCreditRptId());
						for (InsightInterCoServOrderCreateIs createIs : createIsList)
							logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Unknown Exception", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
					}
					logger.error("### Unknown Exception ###", e);
					e.printStackTrace();
				}
			}
		}
	}

//	@Override
	public void processV2CreateCreditNote(String serviceorder, String identifier, Set<String> errorCreateIsSet) {
		logger.debug ("processV2CreateCreditNote - serviceorder: [" + serviceorder + "]");
		if (!SERVICE_ORDER_INTER_COM.equals(serviceorder))
			return;
		List<InsightInterCoServOrderCreateIs> processList = isMapper.getProcessV2CreditNoteList(identifier);
		if (processList != null && processList.size() > 0) {
			logger.debug ("processList size - " + processList.size());
			Map<String, List<InsightInterCoServOrderCreateIs>> map = new HashMap<String, List<InsightInterCoServOrderCreateIs>>();
			for (InsightInterCoServOrderCreateIs createIs : processList) {
				if (!createIs.isTax())
					createIs.setMatchQty(createIs.getInvcDtlCharge().multiply(new BigDecimal(-1)).divide(createIs.getUnitCost(), 4, BigDecimal.ROUND_HALF_UP));
				String key = createIs.getInterCoServOrderType() + "," + createIs.getSignedCo() + "," + createIs.getCurrency() + "," + createIs.getVendorCode() + "," + createIs.getCnLegalNo();
				List<InsightInterCoServOrderCreateIs> createIslist = map.get(key);
				if (createIslist == null)
					createIslist = new ArrayList<InsightInterCoServOrderCreateIs>();
				createIslist.add(createIs);
				map.put(key, createIslist);
			}
			logger.debug ("map size - " + map.size());
			for (Map.Entry<String,List<InsightInterCoServOrderCreateIs>> entry : map.entrySet()) {
				try {
					List<InsightInterCoServOrderCreateIs> tempCreateIsList = entry.getValue();
					InsightInterCoServOrderTaxConfig taxCode = findSuitableTaxCode(entry.getKey(), tempCreateIsList);
					logger.debug("taxCode: " + (taxCode == null ? "NULL" : taxCode.getTaxCode()) + " [" + entry.getKey() + "]");
					List<InsightInterCoServOrderCreateIs> createIsList = new ArrayList<InsightInterCoServOrderCreateIs>();
					boolean hasTax = false;
					for (InsightInterCoServOrderCreateIs createIs : tempCreateIsList) {
						if (!createIs.isTax() || (createIs.getInvcDtlCharge() != null && createIs.getInvcDtlCharge().compareTo(new BigDecimal (0)) != 0)) {
							createIsList.add(createIs);
							if (createIs.isTax())
								hasTax = true;
						}
						else
							logV2TblInterCoServOrderCreateIs(STATE_WARNING_CREATE_IS, "Skip - Amount 0", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
					}
					if (createIsList.size() > 0) {
						if (taxCode == null && hasTax) {
							for (InsightInterCoServOrderCreateIs createIs : createIsList)
								logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Unknown tax line found", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
						}
						else {
							GenerateIsRequest request = generateV2IsRequest(createIsList, taxCode);
							boolean valid = true;
							for (InsightInterCoServOrderCreateIs createIs : createIsList) {
								if (errorCreateIsSet.contains(createIs.getRegion() + "," + createIs.getCnLegalNo()))
									valid = false;
								if (createIs.getProcessRemark() != null && createIs.getProcessRemark().length() > 0)
									valid = false;
							}
							if (valid) {
								if (request != null) {
									GenerateIsResponse response = generateV2Invoice(request, createIsList.get(0).getInterCoServOrderType(), createIsList.get(0).getRptType());
									if (response != null && response.getId() != null) {
										Integer isid = response.getId();
										for (GenerateIsRequestItem item : request.getLineItems()) {
											if (item.getCreateIsList() != null) {
												for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList()) {
													if (TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()))
														logV2TblInterCoServOrderCreateIs(STATE_AWAITING_FIN_VERIFY, "ISID: " + isid + " " + INVOICE_STATUS_AWAITING_FIN_VERIFICATION, isid, createIs.getId(), createIs.getInterCoInvcCreditRptId());
													else
														logV2TblInterCoServOrderCreateIs(STATE_AWAITING_FOR_MATCHING, "ISID: " + isid + " " + INVOICE_STATUS_AWAITING_CN_VERIFICATION, isid, createIs.getId(), createIs.getInterCoInvcCreditRptId());
												}
											}
										}
									}
									else {
										for (GenerateIsRequestItem item : request.getLineItems()) {
											if (item.getCreateIsList() != null) {
												for (InsightInterCoServOrderCreateIs createIs : item.getCreateIsList())
													logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, response.getErrorMsg(), null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
											}
										}
									}
								}
							}
							else {
								for (InsightInterCoServOrderCreateIs createIs : createIsList) {
									if (createIs.getProcessRemark() != null && createIs.getProcessRemark().length() > 0)
										logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, createIs.getProcessRemark(), null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
								}
							}
						}
					}
				}
				catch (Exception e) {
					List<InsightInterCoServOrderCreateIs> createIsList = entry.getValue();
					if (createIsList.size() > 0) {
						isMapper.logTblInterCoInvcCreditRpt(STATE_ERROR_CREATE_IS, "Unknown Exception", null, createIsList.get(0).getInterCoInvcCreditRptId());
						for (InsightInterCoServOrderCreateIs createIs : createIsList)
							logV2TblInterCoServOrderCreateIs(STATE_ERROR_CREATE_IS, "Unknown Exception", null, createIs.getId(), createIs.getInterCoInvcCreditRptId());
					}
					logger.error("### Unknown Exception ###", e);
					e.printStackTrace();
				}
			}
		}
	}

	private InsightInterCoServOrderTaxConfig findSuitableTaxCode (String key, List<InsightInterCoServOrderCreateIs> list) {
//		InsightInterCoServOrderTaxConfig defaultConfig = null;
		try {
			String [] array = key.split(",");
			Integer signedCo = new Integer(array[1]);
			List<InsightInterCoServOrderTaxConfig> configList = isMapper.findTaxCodeConfig(signedCo);
			if (list != null) {
				String taxDesc = "";
				for (InsightInterCoServOrderCreateIs createIs : list) {
					if (createIs.isTax()) {
						taxDesc = createIs.getInvcDtlDescription();
						String taxRateStr = createIs.getInvcDtlTaxRate();
						if (taxDesc.startsWith("Tax -")) {
							BigDecimal taxRate = null;
							if (taxRateStr != null) {
								taxRateStr = createIs.getInvcDtlTaxRate().trim();
								if (taxRateStr.endsWith("%"))
									taxRateStr = taxRateStr.substring(0, taxRateStr.length() - 1);
								try {
									taxRate = new BigDecimal(taxRateStr);
								}
								catch (NumberFormatException nfe) {
								}
							}
							if (taxRate != null) {
								for (InsightInterCoServOrderTaxConfig config : configList) {
									if (config.getTaxRate() != null && config.getTaxRate().doubleValue() == taxRate.doubleValue())
										return config;
								}
							}
						}
						break;
					}
				}
//				for (InsightInterCoServOrderTaxConfig config : configList) {
//					if (config.getTaxRate() != null && config.getTaxRate().doubleValue() == 0.0)
//						defaultConfig = config;
//				}
			}
			if (configList != null) {
				for (InsightInterCoServOrderTaxConfig config : configList) {
					if (config.getDefaultFlag() != null && config.getDefaultFlag().intValue() == 1)
						return config;
				}
			}
		}
		catch (Exception e) {
		}
//		return defaultConfig;
		return null;
	}

	private InsightRefVATCode getTaxCodeFromInterCoServOrderTaxMapping (String key) {
		try {
			String [] array = key.split(",");
			Integer sourceSignedCo = new Integer(array[2]);
			Integer targetSignedCo = new Integer(array[3]);
			String interCoServOrderType = array[4];
			String taxCode = isMapper.getInterCoServOrderTaxCode(sourceSignedCo, targetSignedCo, interCoServOrderType, "AP");
			if (taxCode != null && !"".equals(taxCode))
				return isMapper.getTaxCode(sourceSignedCo, taxCode);
		}
		catch (Exception e) {
		}
		return null;
	}

	private void logTblInterCoServOrderCreateIs (String state, String remark, Integer newIsId, Integer createISId, Integer interCoServOrderId) {
		isMapper.logTblInterCoServOrderCreateIs(state, remark, newIsId, createISId);
		isMapper.logTblInterCoServOrder(state, remark, newIsId, interCoServOrderId);
	}

	private void logV2TblInterCoServOrderCreateIs (String state, String remark, Integer newIsId, Integer createISId, Integer interCoServInvcCreditRptId) {
		isMapper.logTblInterCoServOrderCreateIs(state, remark, newIsId, createISId);
		isMapper.logTblInterCoInvcCreditRpt(state, remark, newIsId == null ? null : newIsId.toString(), interCoServInvcCreditRptId);
	}

	private List<GenerateIsRequest> generateIsRequest(List<InsightInterCoServOrderCreateIs> list, InsightRefVATCode taxCode) {
		if (list == null || list.size() == 0)
			return null;
		GenerateIsRequestItem taxLineItem = null;
		BigDecimal taxLineAmount = new BigDecimal(0);
		if (taxCode != null && taxCode.getRate() != null) {
			taxLineItem = new GenerateIsRequestItem();
			taxLineItem.setTaxCode(taxCode.getTaxCode());
			taxLineItem.setTransactionCost(INV_LINE_TAX_FLAG_TAX);
			taxLineItem.setVendorReference("");
			taxLineItem.setPoNumber("");
			taxLineItem.setItemDescription("Tax");
			taxLineItem.setMatchedItems(new ArrayList<GenerateIsMatchedItem> ());
		}
		List<GenerateIsRequest> outList = new ArrayList<GenerateIsRequest>();
		BigDecimal invoiceAmount = new BigDecimal(0);
		InsightInterCoServOrderCreateIs cis = list.get(0);
		GenerateIsRequest request = new GenerateIsRequest();
		request.setChargeToCompany(cis.getSignedCo());
		request.setVendor(cis.getVendorCode());
		Calendar c = Calendar.getInstance();
		request.setInvoiceNumber(new SimpleDateFormat("yyyyMMddHHmmss").format(c.getTime()) + "-" + outList.size());
		request.setInvoiceDate(c.getTime());
		request.setInvoiceReceiveDate(c.getTime());
		request.setPaymentDueDate(c.getTime());
		request.setCurrency(cis.getCurrency());
		request.setCreator(cis.getCreateUser());
		request.setCnVerifier(cis.getCreateUser());
		request.setFunctionalVerifier(cis.getCreateUser());
		request.setPaymentProcessor(cis.getCreateUser());
		request.setVoucherProcessor(cis.getCreateUser());
		request.setPaymentType("TT");
		request.setLineItems(new ArrayList<GenerateIsRequestItem> ());
//		Calendar from = Calendar.getInstance();
//		from.set(Calendar.DAY_OF_MONTH, 1);
//		Calendar to = Calendar.getInstance();
//		to.set(Calendar.DAY_OF_MONTH, to.getActualMaximum(Calendar.DAY_OF_MONTH));
		InsightInterCoServOrderCreateIs old = null;
		BigDecimal lineChargedAmount;
		for (InsightInterCoServOrderCreateIs createIs : list) {
			GenerateIsRequestItem lineItem;
			if (old == null || old.getInterCoServOrderId().compareTo(createIs.getInterCoServOrderId()) != 0 || old.getCostItemId().compareTo(createIs.getCostItemId()) != 0) {
				lineChargedAmount = new BigDecimal(0);
				lineItem = new GenerateIsRequestItem();
				lineItem.setCreateIsList(new ArrayList<InsightInterCoServOrderCreateIs>());
				lineItem.getCreateIsList().add(createIs);
				lineItem.setVendorReference("");
				lineItem.setPoNumber(createIs.getPoNum());
				lineItem.setPeriodFrom(createIs.getDateFrom());
				lineItem.setPeriodTo(createIs.getDateTo());
				lineItem.setItemDescription(createIs.getDescription());
				if (taxCode != null && taxCode.getRate() != null)
					lineItem.setTaxCode(taxCode.getTaxCode());
				lineItem.setMatchedItems(new ArrayList<GenerateIsMatchedItem> ());
				logger.debug ("LineItems size:  [" + request.getLineItems().size() + "], MAX_LINE_ITEMS_SIZE: [" + MAX_LINE_ITEMS_SIZE + "]");
				if (request.getLineItems().size() == MAX_LINE_ITEMS_SIZE) {
					request.setInvoiceAmount(invoiceAmount);
					if (taxCode != null && taxCode.getRate() != null) {
//						taxLineAmount = invoiceAmount.multiply(taxCode.getRate()).multiply(new BigDecimal("0.01")).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
						taxLineItem.setChargedAmount(taxLineAmount);
						request.getLineItems().add(taxLineItem);
						invoiceAmount = invoiceAmount.add(taxLineAmount);
						request.setInvoiceAmount(invoiceAmount);
						taxLineAmount = new BigDecimal(0);
					}
					outList.add(request);
					logger.debug ("outList size:  [" + outList.size() + "]");
					invoiceAmount = new BigDecimal(0);
					cis = createIs;
					request = new GenerateIsRequest();
					request.setChargeToCompany(cis.getSignedCo());
					request.setVendor(cis.getVendorCode());
					request.setInvoiceNumber(new SimpleDateFormat("yyyyMMddHHmmss").format(c.getTime()) + "-" + outList.size());
					request.setInvoiceDate(c.getTime());
					request.setInvoiceReceiveDate(c.getTime());
					request.setPaymentDueDate(c.getTime());
					request.setCurrency(cis.getCurrency());
					request.setCreator(cis.getCreateUser());
					request.setCnVerifier(cis.getCreateUser());
					request.setFunctionalVerifier(cis.getCreateUser());
					request.setPaymentProcessor(cis.getCreateUser());
					request.setVoucherProcessor(cis.getCreateUser());
					request.setPaymentType("TT");
					request.setLineItems(new ArrayList<GenerateIsRequestItem> ());
				}
				request.getLineItems().add(lineItem);
			}
			else {
				lineItem = request.getLineItems().get(request.getLineItems().size() - 1);
				lineItem.getCreateIsList().add(createIs);
				lineChargedAmount = lineItem.getChargedAmount();
				if (createIs.getDateFrom().compareTo(lineItem.getPeriodFrom()) < 0)
					lineItem.setPeriodFrom(createIs.getDateFrom());
				if (createIs.getDateTo().compareTo(lineItem.getPeriodTo()) > 0)
					lineItem.setPeriodTo(createIs.getDateTo());
			}
			GenerateIsMatchedItem matchedItem = new GenerateIsMatchedItem();
			matchedItem.setReceiptId(createIs.getReceiptId());
			matchedItem.setMatchQty(createIs.getMatchQty());
			lineItem.getMatchedItems().add(matchedItem);
			BigDecimal chargedAmount = createIs.getUnitCost().multiply(createIs.getMatchQty()).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
			if (taxCode != null && taxCode.getRate() != null)
				taxLineAmount = taxLineAmount.add(chargedAmount.multiply(taxCode.getRate()).multiply(new BigDecimal("0.01"))).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
			lineChargedAmount = lineChargedAmount.add(chargedAmount);
			lineItem.setChargedAmount(lineChargedAmount);
			invoiceAmount = invoiceAmount.add(chargedAmount);
			logger.debug("invoiceAmount: " + invoiceAmount + ", chargedAmount: " + chargedAmount);
			old = createIs;
		}
		request.setInvoiceAmount(invoiceAmount);
		if (taxCode != null && taxCode.getRate() != null) {
//			taxLineAmount = invoiceAmount.multiply(taxCode.getRate()).multiply(new BigDecimal("0.01")).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
			taxLineItem.setChargedAmount(taxLineAmount);
			request.getLineItems().add(taxLineItem);
			invoiceAmount = invoiceAmount.add(taxLineAmount);
			request.setInvoiceAmount(invoiceAmount);
		}
		outList.add(request);
		return outList;
	}

	private GenerateIsRequest generateV2IsRequest(List<InsightInterCoServOrderCreateIs> list, InsightInterCoServOrderTaxConfig taxCode) {
		if (list == null || list.size() == 0)
			return null;
		BigDecimal invoiceAmount = new BigDecimal(0);
		InsightInterCoServOrderCreateIs cis = list.get(0);
		GenerateIsRequest request = new GenerateIsRequest();
		request.setChargeToCompany(cis.getSignedCo());
		request.setVendor(cis.getVendorCode());
		Calendar c = Calendar.getInstance();
//		request.setInvoiceNumber(new SimpleDateFormat("yyyyMMddHHmmssSSS").format(c.getTime()));
		String coCode = companyCodeMap.get(Integer.toString(list.get(0).getSignedCo()));
		if (coCode == null) {
			coCode = isMapper.getCompanyCode(list.get(0).getSignedCo());
			if (coCode != null)
				companyCodeMap.put(Integer.toString(list.get(0).getSignedCo()), coCode);
		}
		request.setInvoiceNumber(coCode + "-" + (INVC_CREDIT_RPT_TYPE_INVC.equals(list.get(0).getRptType()) ? list.get(0).getInvcLegalNo() : list.get(0).getCnLegalNo()));
		request.setInvoiceDate(c.getTime());
		request.setInvoiceReceiveDate(c.getTime());
		Calendar dueDate = c;
		dueDate.add(Calendar.DATE, dueDateDelayDay);
		request.setPaymentDueDate(dueDate.getTime());
		request.setCurrency(cis.getCurrency());
		request.setCreator(cis.getCreateUser());
		if ("".equals(defaultCnVerifier) || TYPE_TECHCO_TO_NETCO.equals(list.get(0).getInterCoServOrderType()))
			request.setCnVerifier(cis.getCreateUser());
		else
			request.setCnVerifier(defaultCnVerifier);
		if ("".equals(defaultFunctionalVerifier) || TYPE_TECHCO_TO_NETCO.equals(list.get(0).getInterCoServOrderType()))
			request.setFunctionalVerifier(cis.getCreateUser());
		else
			request.setFunctionalVerifier(defaultFunctionalVerifier);
		request.setPaymentProcessor(cis.getCreateUser());
		request.setVoucherProcessor(cis.getCreateUser());
		request.setPaymentType("TT");
		request.setLineItems(new ArrayList<GenerateIsRequestItem> ());
//		BigDecimal lineChargedAmount = new BigDecimal(0);
		for (InsightInterCoServOrderCreateIs createIs : list) {
			GenerateIsRequestItem lineItem;
			lineItem = new GenerateIsRequestItem();
			lineItem.setCreateIsList(new ArrayList<InsightInterCoServOrderCreateIs>());
			lineItem.getCreateIsList().add(createIs);
			lineItem.setVendorReference("");
			lineItem.setPoNumber(createIs.getPoNum());
			lineItem.setPeriodFrom(createIs.getDateFrom());
			lineItem.setPeriodTo(createIs.getDateTo());
			String lineDesc = (createIs.isAutoGenNonTax() ? createIs.getDescription() : createIs.getInvcDtlDescription()) + " (Cust SR Inv Num: " + (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType()) ? createIs.getCustInvcLegalNo() : createIs.getCustCnLegalNo()) + ")";
			if (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType()) && !TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()) && createIs.getCostItemId() != null)
				lineDesc = lineDesc + ", Target Cost Item ID: " + createIs.getCostItemId() + " (" + createIs.getPoNum() + ")";
			if (lineDesc.length() > 500)
				lineDesc = lineDesc.substring(0, 500);
				lineItem.setItemDescription(lineDesc);
			lineItem.setPeriodFrom(createIs.getDateFrom());
			lineItem.setPeriodTo(createIs.getDateTo());
//			if (taxCode != null && taxCode.getTaxRate() != null)
			if (taxCode != null && taxCode.getTaxCode() != null)
				lineItem.setTaxCode(taxCode.getTaxCode());
			if (createIs.isTax())
				lineItem.setTransactionCost(INV_LINE_TAX_FLAG_TAX);
			else if (TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()) && !createIs.isAutoGen())
				lineItem.setTransactionCost(INV_LINE_TAX_FLAG_NW_OTHERS);
			if ((INVC_CREDIT_RPT_TYPE_CN.equals(createIs.getRptType()) && !createIs.isTax()) || TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType()) && createIs.isAutoGenNonTax()) {
				lineItem.setMatchedItems(new ArrayList<GenerateIsMatchedItem> ());
				GenerateIsMatchedItem matchedItem = new GenerateIsMatchedItem();
				matchedItem.setReceiptId(createIs.getReceiptId());
				matchedItem.setMatchQty(createIs.getMatchQty());
				if (INVC_CREDIT_RPT_TYPE_CN.equals(createIs.getRptType())) {
					List<InsightInterCoInvcCreditRpt> rptList = isMapper.getInvcCreditRptList(createIs.getNewSrId(), createIs.getInvcLegalNo());
					boolean found = false;
					if (rptList != null) {
						for (InsightInterCoInvcCreditRpt rpt : rptList) {
							if (rpt.getDescription() != null && !rpt.getDescription().startsWith("Tax")) {
								if (rpt.getIsNo() != null) {
									try {
										matchedItem.setOriginalInvoiceId(Integer.parseInt(rpt.getIsNo()));
										found = true;
										if (!TYPE_TECHCO_TO_NETCO.equals(createIs.getInterCoServOrderType())) {
											InsightIsInvoice invoice = isMapper.getInsightIsInvoice(matchedItem.getOriginalInvoiceId());
											if (invoice != null) {
												if (invoice.getInvCurrentStep() != null && invoice.getInvCurrentStep().intValue() < 10) {
													List<InsightIsInvLine> invLineList = isMapper.getInsightIsInvLine(matchedItem.getOriginalInvoiceId());
													if (invLineList != null) {
														boolean match = false;
														for (InsightIsInvLine invLine : invLineList) {
															if (invLine.getInvAmount() != null && invLine.getInvAmount().setScale(2, BigDecimal.ROUND_HALF_UP).compareTo(rpt.getCharge().setScale(2, BigDecimal.ROUND_HALF_UP)) == 0) {
																matchedItem.setOriginalInvLineId(invLine.getId());
																match = true;
																break;
															}
														}
														if (!match)
															createIs.setProcessRemark("IS (" + matchedItem.getOriginalInvoiceId() + ") required line item not found");
													}
													else
														createIs.setProcessRemark("IS (" + matchedItem.getOriginalInvoiceId() + ") no line items found");
												}
											}
											else
												createIs.setProcessRemark("IS (" + matchedItem.getOriginalInvoiceId() + ") not found");
										}
									}
									catch (NumberFormatException nfe) {
										createIs.setProcessRemark("Invalid IS number found(" + rpt.getIsNo() + ")");
									}
								}
								else
									createIs.setProcessRemark("IS not yet ready");
							}
						}
					}
					if (!found)
						createIs.setProcessRemark("IS record missed");
				}
				lineItem.getMatchedItems().add(matchedItem);
			}
			logger.debug(createIs.toString());
			BigDecimal chargedAmount = new BigDecimal(0);
			if (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType()))
				chargedAmount = (createIs.isAutoGenNonTax() ? createIs.getUnitCost().multiply(createIs.getMatchQty() == null ? new BigDecimal(1) : createIs.getMatchQty()).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP) : createIs.getInvcDtlCharge());
			else if (INVC_CREDIT_RPT_TYPE_CN.equals(createIs.getRptType()))
				chargedAmount = createIs.getInvcDtlCharge().multiply(new BigDecimal(-1));
//			lineChargedAmount = lineChargedAmount.add(chargedAmount);
//			lineItem.setChargedAmount(lineChargedAmount);
			if (INVC_CREDIT_RPT_TYPE_INVC.equals(createIs.getRptType())) {
				if (createIs.getInvcDtlCharge().compareTo(chargedAmount) != 0)
					chargedAmount = createIs.getInvcDtlCharge();
			}
			else if (INVC_CREDIT_RPT_TYPE_CN.equals(createIs.getRptType())) {
				if (createIs.getInvcDtlCharge().multiply(new BigDecimal(-1)).compareTo(chargedAmount) != 0)
					chargedAmount = createIs.getInvcDtlCharge().multiply(new BigDecimal(-1));
			}
			lineItem.setChargedAmount(chargedAmount);
			invoiceAmount = invoiceAmount.add(chargedAmount);
			logger.debug("invoiceAmount: " + invoiceAmount + ", chargedAmount: " + chargedAmount);
			request.getLineItems().add(lineItem);
		}
		request.setInvoiceAmount(invoiceAmount);
		return request;
	}

	@Override
	public GenerateIsResponse generateInvoice(GenerateIsRequest request) {
		if (request == null)
			return null;
		GenerateIsResponse response = new GenerateIsResponse();
		InsightIsInvoice invoice = getInsightIsInvoice(request);
		costItemMap = new HashMap<Integer, InsightPcCostItem>();
		List<InsightIsInvLine> invLineList = getInsightIsInvLine(request);
		taxCodeMap = new HashMap<String, InsightRefVATCode>();
		String errorMsg = validateInvoice(invoice, invLineList);
		if (errorMsg != null && !errorMsg.trim().isEmpty()) {
			response.setErrorMsg(errorMsg);
			return response;
		}
		invoice.setInsert(true);
		isMapper.updateTblISInvoice(invoice);
		Integer id = invoice.getId();
		response.setId(id);
		logger.debug("id: " + id);
		List<InsightPcActFlow> actFlowList = getInsightPcActFlowList(id, request);
		if (actFlowList != null) {
			for (InsightPcActFlow actFlow : actFlowList)
				isMapper.insertTblPCActFlow(actFlow);
		}
		isMapper.insertTblPCEventLog(getInsightPcEventLog(id, request.getCreator()));
		if (invLineList != null) {
			for (InsightIsInvLine invLine : invLineList) {
				invLine.setInsert(true);
				invLine.setInvoiceId(id);
				isMapper.updateTblISInvLine(invLine);
			}
		}
		// submit
		InsightIsInvoice inv = isMapper.getInsightIsInvoice(id);
		inv.setInvoiceStatus(INVOICE_STATUS_AWAITING_FOR_MATCHING);
		inv.setInvCurrentStep(INV_CURRENT_STEP_AWAITING_FOR_MATCHING);
		isMapper.updateTblISInvoice(inv);
		isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINV, id, request.getCreator(), EVENT_LOG_ACTION_SAVE, INVOICE_STATUS_SAVED, INVOICE_STATUS_AWAITING_FOR_MATCHING, STATUS_CHANGE_BY_CREATOR));
		List<InsightIsInvLine> list = isMapper.getInsightIsInvLine(id);
		if (list != null) {
			String defaultGLCode = isMapper.getDefaultGLCode();
			defaultGLCode = formatAccCode(defaultGLCode);
			for (InsightIsInvLine line : list) {
				line.setCurrentStep(CURRENT_STEP_AWAITING_FOR_MATCHING);
				line.setGlCode(defaultGLCode);
				isMapper.updateTblISInvLine(line);
				isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINVLINE, line.getId(), request.getCreator(), EVENT_LOG_ACTION_SAVE, INVOICE_STATUS_SAVED, INVOICE_STATUS_AWAITING_FOR_MATCHING, STATUS_CHANGE_BY_CREATOR));
				if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0) {
					Integer lineId = line.getId();
					InsightIsMatchCI taxMatchCI = generateInsightIsMatchCIForTax(lineId, line.getInvAmount(), taxCodeMap.get(line.getTaxCode()).getTaxAccount(), request.getCreator());
					taxMatchCI.setInsert(true);
					isMapper.updateTblISMatchCI(taxMatchCI);
				}
			}
		}
		if (invLineList != null) {
			for (InsightIsInvLine invLine : invLineList) {
				if (invLine.getMatchedItems() != null) {
					for (GenerateIsMatchedItem matchedItem : invLine.getMatchedItems()) {
						InsightIsMatchCI matchCI = getInsightIsMatchCI(invLine.getId(), matchedItem, matchedItem.getCostItem(), request.getFunctionalVerifier());
						matchCI.setInsert(true);
						isMapper.updateTblISMatchCI(matchCI);
						Integer ciMatchId = matchCI.getId();
						InsightIsMatchReceipt matchReceipt = getInsightIsMatchReceipt(ciMatchId, matchedItem, request.getFunctionalVerifier());
						isMapper.insertTblISMatchReceipt(matchReceipt);
					}
				}
			}
		}
		// confirm
		InsightIsInvoice inv2 = isMapper.getInsightIsInvoice(id);
		inv2.setInvoiceStatus(INVOICE_STATUS_AWAITING_FIN_VERIFICATION);
		inv2.setInvCurrentStep(INV_CURRENT_STEP_AWAITING_FIN_VERIFICATION);
		inv2.setLastUpdUser(request.getFunctionalVerifier());
		isMapper.updateTblISInvoice(inv2);
		isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINV, id, request.getFunctionalVerifier(), EVENT_LOG_ACTION_CONFIRM, INVOICE_STATUS_AWAITING_FOR_MATCHING, INVOICE_STATUS_AWAITING_FIN_VERIFICATION, STATUS_CHANGE_BY_FUNCTIONAL_VERIFIER));
		List<InsightIsInvLine> list2 = isMapper.getInsightIsInvLine(id);
		if (list2 != null) {
			for (InsightIsInvLine line : list2) {
				line.setCurrentStep(CURRENT_STEP_AWAITING_FIN_VERIFICATION);
				line.setLastUpdUser(request.getFunctionalVerifier());
				isMapper.updateTblISInvLine(line);
				isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINVLINE, line.getId(), request.getFunctionalVerifier(), EVENT_LOG_ACTION_CONFIRM, INVOICE_STATUS_SAVED, INVOICE_STATUS_AWAITING_FIN_VERIFICATION, STATUS_CHANGE_BY_FUNCTIONAL_VERIFIER));
			}
		}
		// verify
//		InsightIsInvoice inv3 = isMapper.getInsightIsInvoice(id);
//		inv3.setInvoiceStatus(INVOICE_STATUS_FIN_VERIFIED);
//		inv3.setInvCurrentStep(INV_CURRENT_STEP_FIN_VERIFIED);
//		inv3.setLastUpdUser(request.getPaymentProcessor());
//		isMapper.updateTblISInvoice(inv3);
//		isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINV, id, request.getPaymentProcessor(), EVENT_LOG_ACTION_VERIFY, INVOICE_STATUS_AWAITING_FIN_VERIFICATION, INVOICE_STATUS_FIN_VERIFIED, STATUS_CHANGE_BY_PAYMENT_PROCESSOR));
//		List<InsightIsInvLine> list3 = isMapper.getInsightIsInvLine(id);
//		if (list3 != null) {
//			for (InsightIsInvLine line : list3) {
//				line.setCurrentStep(CURRENT_STEP_FIN_VERIFIED);
//				line.setLastUpdUser(request.getPaymentProcessor());
//				isMapper.updateTblISInvLine(line);
//				isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINVLINE, line.getId(), request.getPaymentProcessor(), EVENT_LOG_ACTION_CONFIRM, INVOICE_STATUS_AWAITING_FIN_VERIFICATION, INVOICE_STATUS_FIN_VERIFIED, STATUS_CHANGE_BY_PAYMENT_PROCESSOR));
//			}
//		}
//		if (inv3.getNextPaymentSeq() != null && inv3.getNextPaymentSeq().compareTo(NEXT_PAYMENT_SEQ_DEFAULT) == 0)
//			voucherHandshake(inv3, list3, request.getPaymentProcessor());
		return response;
	}

	private GenerateIsResponse generateV2Invoice(GenerateIsRequest request, String type, String rptType) {
		logger.debug("type: " + type + ", rptType: " + rptType);
		if (request == null)
			return null;
		GenerateIsResponse response = new GenerateIsResponse();
		InsightIsInvoice invoice = getInsightIsInvoice(request);
		costItemMap = new HashMap<Integer, InsightPcCostItem>();
		List<InsightIsInvLine> invLineList = getInsightIsInvLine(request);
		taxCodeMap = new HashMap<String, InsightRefVATCode>();
		String errorMsg = validateInvoice(invoice, invLineList);
		logger.debug("errorMsg: " + errorMsg);
		if (errorMsg != null && !errorMsg.trim().isEmpty()) {
			response.setErrorMsg(errorMsg);
			return response;
		}
		invoice.setInsert(true);
		isMapper.updateTblISInvoice(invoice);
		Integer id = invoice.getId();
		response.setId(id);
		logger.debug("id: " + id);
		List<InsightPcActFlow> actFlowList = getInsightPcActFlowList(id, request);
		if (actFlowList != null) {
			for (InsightPcActFlow actFlow : actFlowList)
				isMapper.insertTblPCActFlow(actFlow);
		}
		isMapper.insertTblPCEventLog(getInsightPcEventLog(id, request.getCreator()));
		if (invLineList != null) {
			for (InsightIsInvLine invLine : invLineList) {
				invLine.setInsert(true);
				invLine.setInvoiceId(id);
				isMapper.updateTblISInvLine(invLine);
			}
		}
		// submit
		InsightIsInvoice inv = isMapper.getInsightIsInvoice(id);
		if (INVC_CREDIT_RPT_TYPE_CN.equals(rptType)) {
			inv.setInvoiceStatus(INVOICE_STATUS_AWAITING_CN_VERIFICATION);
			inv.setInvCurrentStep(INV_CURRENT_STEP_AWAITING_CN_VERIFICATION);
		}
		else {
			inv.setInvoiceStatus(INVOICE_STATUS_AWAITING_FOR_MATCHING);
			inv.setInvCurrentStep(INV_CURRENT_STEP_AWAITING_FOR_MATCHING);
		}
		isMapper.updateTblISInvoice(inv);
		isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINV, id, request.getCreator(), EVENT_LOG_ACTION_SAVE, INVOICE_STATUS_SAVED, (INVC_CREDIT_RPT_TYPE_CN.equals(rptType) ? INVOICE_STATUS_AWAITING_CN_VERIFICATION : INVOICE_STATUS_AWAITING_FOR_MATCHING), STATUS_CHANGE_BY_CREATOR));
		List<InsightIsInvLine> list = isMapper.getInsightIsInvLine(id);
		if (list != null) {
			List<InsightGenericCode> trxList = null;
			String defaultGLCode = isMapper.getDefaultGLCode();
			defaultGLCode = formatAccCode(defaultGLCode);
			for (InsightIsInvLine line : list) {
				if (INVC_CREDIT_RPT_TYPE_CN.equals(rptType))
					line.setCurrentStep(CURRENT_STEP_AWAITING_CN_VERIFICATION);
				else
					line.setCurrentStep(CURRENT_STEP_AWAITING_FOR_MATCHING);
				line.setGlCode(defaultGLCode);
				isMapper.updateTblISInvLine(line);
				isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINVLINE, line.getId(), request.getCreator(), EVENT_LOG_ACTION_SAVE, INVOICE_STATUS_SAVED, (INVC_CREDIT_RPT_TYPE_CN.equals(rptType) ? INVOICE_STATUS_AWAITING_CN_VERIFICATION : INVOICE_STATUS_AWAITING_FOR_MATCHING), STATUS_CHANGE_BY_CREATOR));
				if (TYPE_TECHCO_TO_NETCO.equals(type) && line.getTaxFlag().compareTo(new Integer(0)) > 0) {
					Integer lineId = line.getId();
					String glCode = "";
					if (line.getTaxFlag().compareTo(INV_LINE_TAX_FLAG_TAX) == 0) {
						logger.debug(taxCodeMap == null ? "taxCodeMap is NULL" : "taxCodeMap NOT NULL");
						logger.debug("taxCode: " + line.getTaxCode());
						if (line.getTaxCode() != null && line.getTaxCode().length() > 0)
							glCode = taxCodeMap.get(line.getTaxCode()).getTaxAccount();
					}
					else if (line.getTaxFlag().compareTo(INV_LINE_TAX_FLAG_NW_OTHERS) == 0) {
						if (trxList == null)
							trxList = isMapper.getGenericCode2(CODE_TYPE_SYS_DEFAULT, CODE_CAT_IS_TRX_CODE, "" + INV_LINE_TAX_FLAG_NW_OTHERS);
						if (trxList != null && trxList.size() > 0)
							glCode = trxList.get(0).getDescription();
					}
					InsightIsMatchCI taxMatchCI = generateInsightIsMatchCIForTax(lineId, line.getInvAmount(), glCode, request.getCreator());
					taxMatchCI.setInsert(true);
					isMapper.updateTblISMatchCI(taxMatchCI);
				}
			}
		}
		if (invLineList != null) {
			for (InsightIsInvLine invLine : invLineList) {
				if (invLine.getMatchedItems() != null) {
					BigDecimal totalMatchAmt = new BigDecimal(0);
					Integer lastCiMatchId = null;
					for (GenerateIsMatchedItem matchedItem : invLine.getMatchedItems()) {
						InsightIsMatchCI matchCI = getInsightIsMatchCI(invLine.getId(), matchedItem, matchedItem.getCostItem(), request.getFunctionalVerifier());
						if (matchCI != null)
							totalMatchAmt = totalMatchAmt.add(matchCI.getAmount());
						matchCI.setInsert(true);
						isMapper.updateTblISMatchCI(matchCI);
						Integer ciMatchId = matchCI.getId();
						lastCiMatchId = ciMatchId;
						InsightIsMatchReceipt matchReceipt = getInsightIsMatchReceipt(ciMatchId, matchedItem, request.getFunctionalVerifier());
						isMapper.insertTblISMatchReceipt(matchReceipt);
					}
					BigDecimal diff = invLine.getInvAmount().subtract(invLine.getDisputeAmount() == null ? new BigDecimal(0) : invLine.getDisputeAmount()).subtract(totalMatchAmt);
					if (diff.compareTo(new BigDecimal(0)) != 0 && lastCiMatchId != null)
						isMapper.updateTblISMatchCIAmount(lastCiMatchId, diff);
				}
			}
		}
		if (TYPE_TECHCO_TO_NETCO.equals(type)) {	
			// confirm
			InsightIsInvoice inv2 = isMapper.getInsightIsInvoice(id);
			inv2.setInvoiceStatus(INVOICE_STATUS_AWAITING_FIN_VERIFICATION);
			inv2.setInvCurrentStep(INV_CURRENT_STEP_AWAITING_FIN_VERIFICATION);
			inv2.setLastUpdUser(request.getFunctionalVerifier());
			isMapper.updateTblISInvoice(inv2);
			isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINV, id, request.getFunctionalVerifier(), EVENT_LOG_ACTION_CONFIRM, (INVC_CREDIT_RPT_TYPE_CN.equals(rptType) ? INVOICE_STATUS_AWAITING_CN_VERIFICATION : INVOICE_STATUS_AWAITING_FOR_MATCHING), INVOICE_STATUS_AWAITING_FIN_VERIFICATION, STATUS_CHANGE_BY_FUNCTIONAL_VERIFIER));
			List<InsightIsInvLine> list2 = isMapper.getInsightIsInvLine(id);
			if (list2 != null) {
				for (InsightIsInvLine line : list2) {
					line.setCurrentStep(CURRENT_STEP_AWAITING_FIN_VERIFICATION);
					line.setLastUpdUser(request.getFunctionalVerifier());
					isMapper.updateTblISInvLine(line);
					isMapper.insertTblPCEventLog(getStatusChangeInsightPcEventLog(EVENT_LOG_LEVEL_IND_ISINVLINE, line.getId(), request.getFunctionalVerifier(), EVENT_LOG_ACTION_CONFIRM, INVOICE_STATUS_SAVED, INVOICE_STATUS_AWAITING_FIN_VERIFICATION, STATUS_CHANGE_BY_FUNCTIONAL_VERIFIER));
				}
			}
		}
		return response;
	}

	private InsightIsInvoice getInsightIsInvoice(GenerateIsRequest request) {
		InsightIsInvoice invoice = new InsightIsInvoice();
		invoice.setSignedCo(request.getChargeToCompany());
		invoice.setVendorCode(request.getVendor());
		invoice.setInvoiceNum(request.getInvoiceNumber());
		invoice.setNormalizedInvoiceNum(normalizedInvoiceNum(request.getInvoiceNumber()));
		invoice.setReceiveDate(request.getInvoiceReceiveDate());
		invoice.setInvoiceDate(request.getInvoiceDate());
		invoice.setDueDate(request.getPaymentDueDate());
		invoice.setCurrency(request.getCurrency());
		if (request.getInvoiceAmount() == null)
			invoice.setInvoiceAmount(new BigDecimal(0));
		else
			invoice.setInvoiceAmount(request.getInvoiceAmount().setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
		invoice.setCreateUser(request.getCreator());
		invoice.setLastUpdUser(request.getCreator());
		invoice.setPaymentCode(request.getPaymentType());
		invoice.setInvoiceStatus(INVOICE_STATUS_SAVED);
		invoice.setInvCurrentStep(INV_CURRENT_STEP_SAVED);
		invoice.setNextPaymentSeq(NEXT_PAYMENT_SEQ_DEFAULT);
		invoice.setNettingFlag(CommonUtil.isEmpty(request.getNettingFlag()) ? NETTING_FLAG_INTER_HOLDCOS : request.getNettingFlag());
		invoice.setPaymentTerm("");
		invoice.setPaytoCode(CommonUtil.isEmpty(request.getPayTo()) ? "" : request.getPayTo());
		invoice.setChargeCompName("");
		return invoice;
	}

	private String normalizedInvoiceNum(String in) {
		if (in == null)
			return null;
		return in.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
	}

	private List<InsightIsInvLine> getInsightIsInvLine(GenerateIsRequest request) {
		List<InsightIsInvLine> list = null;
		if (request.getLineItems() != null) {
			list = new ArrayList<InsightIsInvLine>();
			int i = 1;
			for (GenerateIsRequestItem reqItem : request.getLineItems()) {
				InsightIsInvLine invLine = new InsightIsInvLine();
				invLine.setInvoiceLine(new Integer(i));
				invLine.setVendorRef(reqItem.getVendorReference());
				invLine.setPoNum(reqItem.getPoNumber());
				invLine.setPeriodFrom(reqItem.getPeriodFrom());
				invLine.setPeriodTo(reqItem.getPeriodTo());
				invLine.setChargeQty(reqItem.getQuantity());
				invLine.setDescription(reqItem.getItemDescription());
				if (reqItem.getChargedAmount() == null)
					invLine.setInvAmount(new BigDecimal(0));
				else
					invLine.setInvAmount(reqItem.getChargedAmount().setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
				if (reqItem.getDisputeAmount() == null)
					invLine.setDisputeAmount(new BigDecimal(0));
				else
					invLine.setDisputeAmount(reqItem.getDisputeAmount().setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
				if (reqItem.getTransactionCost() == null)
					invLine.setTaxFlag(INV_LINE_TAX_FLAG_DEFAULT);
				else
					invLine.setTaxFlag(reqItem.getTransactionCost());
				if (reqItem.getTaxCode() == null)
					invLine.setTaxCode("");
				else
					invLine.setTaxCode(reqItem.getTaxCode());
				if (reqItem.getRequester() == null)
					invLine.setPrRequester("");
				else
					invLine.setPrRequester(reqItem.getRequester());
				invLine.setCurrentStep(CURRENT_STEP_SAVED);
				invLine.setRecordType(RECORD_TYPE_CHARGE);
				if (invLine.getInvAmount() != null && invLine.getInvAmount().compareTo(new BigDecimal(0)) < 0)
					invLine.setRecordType(RECORD_TYPE_CN);
				invLine.setNettingFlag(CommonUtil.isEmpty(request.getNettingFlag()) ? NETTING_FLAG_INTER_HOLDCOS : request.getNettingFlag());
				invLine.setCreateUser(request.getCreator());
				invLine.setLastUpdUser(request.getCreator());
				invLine.setLineStatus("");
				invLine.setGlCode("");
				invLine.setTaxAmount(reqItem.getCalculatedTaxAmount() == null ? new BigDecimal(0) : reqItem.getCalculatedTaxAmount());
				if (reqItem.getMatchedItems() != null) {
					for (GenerateIsMatchedItem matchedItem : reqItem.getMatchedItems()) {
						if (matchedItem.getReceiptId() != null) {
							InsightPcCostItem costItem = isMapper.getInsightPcCostItem(matchedItem.getReceiptId());
							matchedItem.setCostItem(costItem);
							costItemMap.put(costItem.getId(), costItem);
						}
					}
				}
				invLine.setMatchedItems(reqItem.getMatchedItems());
				list.add(invLine);
				i ++;
			}
		}
		return list;
	}

	private String validateInvoice(InsightIsInvoice invoice, List<InsightIsInvLine> invLineList) {
		return validateInvoice(invoice, invLineList, null);
	}

	private String validateInvoice(InsightIsInvoice invoice, List<InsightIsInvLine> invLineList, String type) {
		if (invoice == null)
			return "Invalid input found";
		if (invoice.getSignedCo() == null)
			return "Invalid chargeToCompany found";
		String companyName = isMapper.getCompanyName(invoice.getSignedCo());
		if (companyName == null || companyName.trim().isEmpty())
			return "Invalid chargeToCompany (" + invoice.getSignedCo() + ") found";
		if (invoice.getVendorCode() == null || invoice.getVendorCode().trim().isEmpty())
			return "Invalid vendor found";
		if (invoice.getInvoiceNum() == null || invoice.getInvoiceNum().trim().isEmpty())
			return "Invalid invoiceNumber found";
		if (invoice.getInvoiceNum().indexOf("'") >= 0)
			return "Invoice Number not allow single quote!";
		if (isMapper.checkInvNumInOldInvoice(invoice.getVendorCode(), invoice.getInvoiceNum()) > 0)
			return "Invoice number " + invoice.getInvoiceNum() + " is duplicated with legacy invoice data.";
		List<String> list = isMapper.checkInvNumInInvoice(invoice.getVendorCode(), invoice.getInvoiceNum());
		if (list != null && list.size() > 0)
			return "Invoice number " + invoice.getInvoiceNum() + " is duplicated with " + list.get(0) + ", Vendor " + invoice.getVendorCode() + ", charge to company " + companyName + ".";
		if (invoice.getCurrency() == null || invoice.getCurrency().trim().isEmpty())
			return "Invalid currency found";
		DEFAULT_DECIMAL_PLACES = 2;
		if ("JPY".equals(invoice.getCurrency()) || "KRW".equals(invoice.getCurrency()))
			DEFAULT_DECIMAL_PLACES = 0;
		List<InsightRefVATCode> taxCodeList = isMapper.getTaxCodeList(invoice.getSignedCo());
		BigDecimal invoiceTotalAmount = new BigDecimal (0);
//		BigDecimal totalInvTaxAmt = new BigDecimal(0);
//		BigDecimal totalInvChgTaxAmt = new BigDecimal(0);
		if (invLineList != null) {
			for (InsightIsInvLine invLine : invLineList) {
				logger.debug("invLine.getInvAmount: " + invLine.getInvAmount());
				invoiceTotalAmount = invoiceTotalAmount.add(invLine.getInvAmount());
				if (taxCodeList == null || taxCodeList.size() == 0) {
					if (invLine.getTaxCode() != null && !invLine.getTaxCode().trim().isEmpty())
						return "Invalid Tax Code found for line item " + invLine.getInvoiceLine();
				}
				else {
					taxCodeMap = taxCodeList.stream().collect(Collectors.toMap(InsightRefVATCode::getTaxCode, item -> item));
					if ((invLine.getTaxCode() == null || invLine.getTaxCode().trim().isEmpty()))
						return "Line item " + invLine.getInvoiceLine() + " is missing Tax Code";
					InsightRefVATCode refVATCode = taxCodeMap.get(invLine.getTaxCode().trim());
					if (refVATCode == null)
						return "Invalid Tax Code (" + invLine.getTaxCode() + ") found for line item " + invLine.getInvoiceLine();
					if (invLine.getTaxFlag().compareTo(TRANSACTION_COST_TAX) != 0) {
						BigDecimal calculatedTaxAmount = invLine.getInvAmount().multiply(refVATCode.getRate()).multiply(new BigDecimal("0.01"));
						BigDecimal reverseTaxAmt = calculatedTaxAmount.multiply(refVATCode.getReverseRate()).multiply(new BigDecimal("0.01"));
						calculatedTaxAmount = calculatedTaxAmount.subtract(reverseTaxAmt);
						invLine.setTaxAmount(calculatedTaxAmount.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
					}
				}
			}
		}
		invoiceTotalAmount = invoiceTotalAmount.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_FLOOR);
		BigDecimal invoiceAmount = invoice.getInvoiceAmount();
		invoiceAmount = invoiceAmount.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_FLOOR);
		logger.debug("invoiceTotalAmount: " + invoiceTotalAmount + ", invoiceAmount: " + invoiceAmount);
		if (invoiceTotalAmount.compareTo(invoiceAmount) != 0)
			return "Sum of Invoice Line Items must be equal to Invoiced amount.";
		if (invLineList != null) {
			Map<Integer, BigDecimal> map = new HashMap<Integer, BigDecimal>();
			for (InsightIsInvLine invLine : invLineList) {
				BigDecimal totalPaymentAmount = new BigDecimal (0);
				BigDecimal totalDisputeAmount = new BigDecimal (0);
				if (invLine.getMatchedItems() != null) {
					for (GenerateIsMatchedItem matchedItem : invLine.getMatchedItems()) {
						if (matchedItem.getReceiptId() == null)
							return "Invalid receiptId found in line " + invLine.getInvoiceLine();
						if (matchedItem.getMatchQty() == null)
							return "Invalid matchQty found in line " + invLine.getInvoiceLine();
						if (matchedItem.getCostItem() == null)
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found in line " + invLine.getInvoiceLine();
						if (matchedItem.getCostItem().getSignedCo() == null || invoice.getSignedCo().intValue() != matchedItem.getCostItem().getSignedCo().intValue())
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found [SignedCo] in line " + invLine.getInvoiceLine();
						if (matchedItem.getCostItem().getCurrency() == null || matchedItem.getCostItem().getCurrency().trim().isEmpty() || !invoice.getCurrency().trim().equals(matchedItem.getCostItem().getCurrency().trim()))
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found [Currency] in line " + invLine.getInvoiceLine();
						if (matchedItem.getCostItem().getUnitCost() == null)
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found [UnitCost] in line " + invLine.getInvoiceLine();
						if (matchedItem.getCostItem().getVendorCode() == null || matchedItem.getCostItem().getVendorCode().trim().isEmpty())
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found [VendorCode] in line " + invLine.getInvoiceLine();
						List<String> vendorList = isMapper.getSamePaymentGroupVendorList(invoice.getVendorCode().trim());
						if (vendorList == null)
							vendorList = new ArrayList<String>();
						if (vendorList.size() == 0)
							vendorList.add(invoice.getVendorCode().trim());
						boolean found = false;
						for (String vendorCode : vendorList) {
							if (matchedItem.getCostItem().getVendorCode().trim().equals(vendorCode))
								found = true;
						}
						if (!found)
							return "Invalid receiptId (" + matchedItem.getReceiptId() + ") found [VendorCode (" + matchedItem.getCostItem().getVendorCode() + ")] in line " + invLine.getInvoiceLine();
						BigDecimal paymentAmount = matchedItem.getCostItem().getUnitCost().multiply(matchedItem.getMatchQty()).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
						totalPaymentAmount = totalPaymentAmount.add(paymentAmount);
						logger.debug("paymentAmount: " + paymentAmount + ", totalPaymentAmount: " + totalPaymentAmount);
						if (map.get(matchedItem.getReceiptId()) == null)
							map.put(matchedItem.getReceiptId(), matchedItem.getMatchQty());
						else
							map.put(matchedItem.getReceiptId(), map.get(matchedItem.getReceiptId()).add(matchedItem.getMatchQty()));
					}
				}
				if (invLine.getTaxFlag().compareTo(TRANSACTION_COST_TAX) != 0) {
					if (invLine.getDisputeAmount() != null)
						totalDisputeAmount = totalDisputeAmount.add(invLine.getDisputeAmount());
					BigDecimal checkValue = totalPaymentAmount.add(totalDisputeAmount);
					checkValue = checkValue.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
					BigDecimal invAmount = invLine.getInvAmount();
					invAmount = invAmount.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
					logger.debug("invAmount: " + invAmount + ", checkValue: " + checkValue);
					if (TYPE_TECHCO_TO_NETCO.equals(type) && invAmount.compareTo(checkValue) != 0)
						return "Amounts not matched in line " + invLine.getInvoiceLine() + ". Please validate.";
				}
			}
			for (Integer receiptId : map.keySet()) {
				BigDecimal remainingQuantity = isMapper.getRemainingQuantity(receiptId);
				if (remainingQuantity == null)
					return "Sum of matchQty(s) is larger than remaining quantity for receiptId (" + receiptId + ")";
				remainingQuantity = remainingQuantity.setScale(4, BigDecimal.ROUND_DOWN);
				BigDecimal sumMatchQty = map.get(receiptId);
				sumMatchQty = sumMatchQty.setScale(4, BigDecimal.ROUND_DOWN);
				if (sumMatchQty.compareTo(remainingQuantity) == 1)
					return "Sum of matchQty(" + sumMatchQty + ") is larger than remaining quantity (" + remainingQuantity + ") for receiptId (" + receiptId + ")";
			}
		}
		return "";
	}

	private List<InsightPcActFlow> getInsightPcActFlowList(Integer id, GenerateIsRequest request) {
		List<InsightPcActFlow> list = isMapper.getInsightPcActFlow();
		if (list != null) {
			for (InsightPcActFlow actFlow : list) {
				actFlow.setReferenceID(id);
				actFlow.setLevelInd(ACT_FLOW_LEVEL_IND_IS);
				switch (actFlow.getSequence().intValue()) {
					case 1:
						if (request.getCreator() != null)
							actFlow.setActionUser(request.getCreator());
						break;
					case 3:
						if (request.getCnVerifier() != null)
							actFlow.setActionUser(request.getCnVerifier());
						break;
					case 4:
						if (request.getFunctionalVerifier() != null)
							actFlow.setActionUser(request.getFunctionalVerifier());
						break;
					case 10:
						if (request.getPaymentProcessor() != null)
							actFlow.setActionUser(request.getPaymentProcessor());
						break;
					case 11:
						if (request.getVoucherProcessor() != null)
							actFlow.setActionUser(request.getVoucherProcessor());
						break;
					case 12:
						if (request.getPaymentProcessor() != null)
							actFlow.setActionUser(request.getPaymentProcessor());
						break;
				}
			}
		}
		return list;
	}

	private InsightPcEventLog getInsightPcEventLog(Integer id, String logUser) {
		InsightPcEventLog eventLog = new InsightPcEventLog();
		eventLog.setLevelInd(EVENT_LOG_LEVEL_IND_ISINV);
		eventLog.setReferenceID(id);
		eventLog.setLogUser(logUser);
		eventLog.setDocType(EVENT_LOG_DOC_TYPE_INVOICE);
		eventLog.setAction("");
		eventLog.setDescription(EVENT_LOG_DESCRIPTION_DEFAULT);
		return eventLog;
	}

	private InsightPcEventLog getStatusChangeInsightPcEventLog(String levelInd, Integer id, String logUser, String action, String fromStatus, String toStatus, String by) {
		InsightPcEventLog eventLog = new InsightPcEventLog();
		eventLog.setLevelInd(levelInd);
		eventLog.setReferenceID(id);
		eventLog.setLogUser(logUser);
		eventLog.setDocType(EVENT_LOG_DOC_TYPE_STATUS);
		eventLog.setAction(action);
		eventLog.setDescription("status changed from " + fromStatus + " to " + toStatus + " by " + by);
		return eventLog;
	}

	private String formatAccCode(String in) {
		if (in == null)
			return null;
		return in.replaceAll("[^A-Za-z0-9]", "");
	}

	private InsightIsMatchCI getInsightIsMatchCI(Integer invLineId, GenerateIsMatchedItem matchedItem, InsightPcCostItem costItem, String user) {
		InsightIsMatchCI matchCI = new InsightIsMatchCI();
		matchCI.setInvLineId(invLineId);
		matchCI.setCostItemId(costItem.getId());
		matchCI.setQuantity(matchedItem.getMatchQty());
		matchCI.setAmount(costItem.getUnitCost().multiply(matchedItem.getMatchQty()).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
		matchCI.setGlCode(formatAccCode(costItem.getGlCode()));
		matchCI.setVoucherId(new Integer(0));
		matchCI.setOriginalInvoiceId(matchedItem.getOriginalInvoiceId());
		matchCI.setOriginalInvLineId(matchedItem.getOriginalInvLineId());
		matchCI.setCreateUser(user);
		matchCI.setLastUpdUser(user);
		return matchCI;
	}

	private InsightIsMatchCI generateInsightIsMatchCIForTax(Integer invLineId, BigDecimal amount, String glCode, String user) {
		InsightIsMatchCI matchCI = new InsightIsMatchCI();
		matchCI.setInvLineId(invLineId);
		matchCI.setCostItemId(new Integer(0));
		matchCI.setQuantity(new BigDecimal(1));
		matchCI.setAmount(amount.setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP));
		matchCI.setGlCode(formatAccCode(glCode));
		matchCI.setVoucherId(new Integer(0));
		matchCI.setCreateUser(user);
		matchCI.setLastUpdUser(user);
		return matchCI;
	}

	private InsightIsMatchReceipt getInsightIsMatchReceipt(Integer ciMatchId, GenerateIsMatchedItem matchedItem, String user) {
		InsightIsMatchReceipt matchReceipt = new InsightIsMatchReceipt();
		matchReceipt.setCiMatchId(ciMatchId);
		matchReceipt.setReceiptId(matchedItem.getReceiptId());
		matchReceipt.setMatchQty(matchedItem.getMatchQty());
		matchReceipt.setCreateUser(user);
		matchReceipt.setLastUpdUser(user);
		return matchReceipt;
	}
/*
	private void voucherHandshake(InsightIsInvoice inv, List<InsightIsInvLine> inList, String user) {
		if (inList == null || inList.size() == 0)
			return;
		Date now = new Date();
		SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
		Date today = now;
		try {
			today = formatter.parse(formatter.format(now));
		}
		catch(ParseException pe) {
		}
		Date applyDate = getApplyDate(today);
		String identifier = "IS" + String.format("%08d", inv.getId()) + "-" + new SimpleDateFormat("yyyyMMddHHmmss").format(now);
		String docCtrlNum = "IS" + String.format("%08d", inv.getId()) + "-1";
		String epicorNextVoucherNo = "VO1000";
		String epicorNextDmNo = "DB1000";
		int voucherLine = 0;
		int vLine = 0;
		int dmLine = 0;
		String companyCode = isMapper.getCompanyCode(inv.getSignedCo());
		BigDecimal voucherTotalAmount = new BigDecimal(0);
		BigDecimal dmTotalAmount = new BigDecimal(0);
		List<InsightIsApinpcdt> cdtList = new ArrayList<InsightIsApinpcdt>();
		List<InsightIsApinpchg> chgList = new ArrayList<InsightIsApinpchg>();
		List<InsightIsInvLine> list = new ArrayList<InsightIsInvLine>();
		for (InsightIsInvLine line : inList) {
			if (line.getInvAmount().compareTo(new BigDecimal(0)) != 0)
				list.add(line);
		}
		if (list.size() == 0)
			return;
		InsightIsVoucher voucher = getInsightIsVoucher(inv, user, today);
		voucher.setInsert(true);
		isMapper.updateTblVoucher(voucher);
		Integer voucherId = voucher.getId();
		String vendOrderNum = "";
		String locationCode = "";
		for (InsightIsInvLine line : list) {
			boolean invLineTaxNonDeduct = false;
			boolean invLineTaxReverse = false;
			InsightRefVATCode refVATCode = null;
			BigDecimal isInvLineNonDeductAmount = new BigDecimal(0);
			BigDecimal afterNonDeductTaxAmount = new BigDecimal(0);
			BigDecimal invLineTaxAmt = new BigDecimal(0);
			BigDecimal negInvLineTaxAmt = new BigDecimal(0);
			BigDecimal remainingAmount = new BigDecimal(0);
			vendOrderNum = line.getVendorRef();
			if (line.getTaxCode() != null) {
				refVATCode = taxCodeMap.get(line.getTaxCode().trim());
				if (refVATCode != null && refVATCode.getNonDeductAccount() != null && !refVATCode.getNonDeductAccount().isEmpty()) {
					invLineTaxNonDeduct = true;
					isInvLineNonDeductAmount = line.getInvAmount().multiply(refVATCode.getNonDeductRate()).divide(new BigDecimal(100)).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
					afterNonDeductTaxAmount = line.getInvAmount().subtract(isInvLineNonDeductAmount).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
				}
				if (refVATCode != null && refVATCode.getReverseTaxAccount() != null && !refVATCode.getReverseTaxAccount().isEmpty()) {
					invLineTaxReverse = true;
					invLineTaxAmt = line.getInvAmount().multiply(refVATCode.getRate()).divide(new BigDecimal(100)).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
					negInvLineTaxAmt = new BigDecimal(0).subtract(invLineTaxAmt).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
				}
			}
			BigDecimal totalMatchedCIAmt = new BigDecimal(0);
			List<InsightIsMatchCI> matchCiList = isMapper.getInsightIsMatchCI(line.getId());
			int matchedCICount = 0;
			if (matchCiList != null) {
				for (InsightIsMatchCI matchCi : matchCiList) {
					if (matchCi.getAmount() != null && matchCi.getAmount().compareTo(new BigDecimal(0)) != 0) {
						matchedCICount ++;
						totalMatchedCIAmt = totalMatchedCIAmt.add(matchCi.getAmount());
					}
				}
				remainingAmount = line.getInvAmount().subtract(totalMatchedCIAmt).setScale(DEFAULT_DECIMAL_PLACES, BigDecimal.ROUND_HALF_UP);
				boolean first = true;
				for (InsightIsMatchCI matchCi : matchCiList) {
					vLine ++;
					matchCi.setVoucherId(voucherId);
					matchCi.setVoucherLine(new Integer(vLine));
					isMapper.updateTblISMatchCI(matchCi);
					InsightPcCostItem ci = costItemMap.get(matchCi.getCostItemId());
					if (ci != null)
						locationCode = ci.getShipToLoc();
					// Fully matched item
					if (remainingAmount.compareTo(new BigDecimal(0)) == 0) {
						if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && invLineTaxNonDeduct) {
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "01", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, afterNonDeductTaxAmount, today, companyCode));
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "02", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, isInvLineNonDeductAmount, today, companyCode));
							vLine ++;
						}
						else
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "03", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, matchCi.getAmount(), today, companyCode));
						if (invLineTaxReverse) {
							vLine ++;
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "04", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, invLineTaxAmt, today, companyCode));
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "05", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, negInvLineTaxAmt, today, companyCode));
							vLine ++;
						}
					}
					// Not fully matched item
					else {
						if (first) {
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "06", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, matchCi.getAmount(), today, companyCode));
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "07", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, remainingAmount, today, companyCode));
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "08", epicorNextDmNo, DEBIT_MEMO, ++ dmLine, refVATCode, remainingAmount, today, companyCode));
							vLine ++;
						}
						else
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "09", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, matchCi.getAmount(), today, companyCode));
						if (invLineTaxReverse) {
							vLine ++;
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "10", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, invLineTaxAmt, today, companyCode));
							cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, matchCi, "11", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, negInvLineTaxAmt, today, companyCode));
							vLine ++;
						}
					}
					first = false;
				}
			}
			// end of all matched record
			// IS Item without MatchCI Record
			if (line.getDisputeAmount() != null && line.getDisputeAmount().compareTo(new BigDecimal(0)) == 0 && matchedCICount == 0) {
				if (invLineTaxReverse) {
					vLine ++;
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "12", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, line.getInvAmount(), today, companyCode));
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "13", epicorNextDmNo, DEBIT_MEMO, ++ dmLine, refVATCode, line.getInvAmount(), today, companyCode));
				}
				if (invLineTaxReverse) {
					vLine ++;
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "14", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, invLineTaxAmt, today, companyCode));
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "15", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, negInvLineTaxAmt, today, companyCode));
					vLine ++;
				}
				dmTotalAmount = dmTotalAmount.add(line.getInvAmount());
			}
			// add dispute
			if (line.getDisputeAmount() != null && line.getDisputeAmount().compareTo(new BigDecimal(0)) > 0 && matchedCICount == 0) {
				vLine ++;
				cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "16", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, line.getDisputeAmount(), today, companyCode));
				cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "17", epicorNextDmNo, DEBIT_MEMO, ++ dmLine, refVATCode, line.getDisputeAmount(), today, companyCode));
				if (line.getInvAmount().subtract(line.getDisputeAmount()).compareTo(new BigDecimal(0)) != 0) {
					BigDecimal invLineAmtAfterDispute = line.getInvAmount().subtract(line.getDisputeAmount());
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "30", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, invLineAmtAfterDispute, today, companyCode));
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "31", epicorNextDmNo, DEBIT_MEMO, ++ dmLine, refVATCode, invLineAmtAfterDispute, today, companyCode));
					vLine ++;
					dmTotalAmount = dmTotalAmount.add(invLineAmtAfterDispute);
				}
				if (invLineTaxReverse) {
					vLine ++;
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "18", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, invLineTaxAmt, today, companyCode));
					cdtList.add(getInsightIsApinpcdt(inv, identifier, user, line, null, "19", epicorNextVoucherNo, VOUCHER, ++ voucherLine, refVATCode, negInvLineTaxAmt, today, companyCode));
					vLine ++;
				}
				dmTotalAmount = dmTotalAmount.add(line.getDisputeAmount());
			}
			voucherTotalAmount = voucherTotalAmount.add(line.getInvAmount());
			dmTotalAmount = dmTotalAmount.add(remainingAmount);
		}
		// Voucher Header
		if (list.size() > 0) {
			if (dmTotalAmount.compareTo(new BigDecimal(0)) > 0) {
				chgList.add(getInsightIsApinpchg(inv, identifier, user, voucherId, epicorNextVoucherNo, VOUCHER, docCtrlNum, USER_TRX_TYPE_CODE_STANDARD, vendOrderNum, applyDate, today, locationCode, companyCode, " ", new Integer(0), voucherTotalAmount));
				chgList.add(getInsightIsApinpchg(inv, identifier, user, voucherId, epicorNextDmNo, DEBIT_MEMO, docCtrlNum + "D", USER_TRX_TYPE_CODE_D_MEMO, vendOrderNum, applyDate, today, LOCATION_CODE_NA, companyCode, epicorNextVoucherNo, new Integer(1), dmTotalAmount));
			}
			else
				chgList.add(getInsightIsApinpchg(inv, identifier, user, voucherId, epicorNextVoucherNo, VOUCHER, docCtrlNum, USER_TRX_TYPE_CODE_STANDARD, vendOrderNum, applyDate, today, locationCode, companyCode, " ", new Integer(0), voucherTotalAmount));
		}
		if (cdtList != null) {
			for (InsightIsApinpcdt cdt : cdtList)
				isMapper.insertTblISApinpcdt(cdt);
		}
		if (chgList != null) {
			for (InsightIsApinpchg chg : chgList)
				isMapper.insertTblISApinpchg(chg);
		}
		InsightIsVoucher voucherToBeUpdated = isMapper.getInsightIsVoucher(voucherId);
		voucherToBeUpdated.setVoucherNum(epicorNextVoucherNo);
		voucherToBeUpdated.setVoucherAmt(voucherTotalAmount);
		voucherToBeUpdated.setApplyDate(applyDate);
		if (dmTotalAmount.compareTo(new BigDecimal(0)) > 0) {
			voucherToBeUpdated.setDmNum(epicorNextDmNo);
			voucherToBeUpdated.setDmAmt(dmTotalAmount);
		}
		isMapper.updateTblVoucher(voucherToBeUpdated);
	}

	private Date getApplyDate(Date today) {
		List<InsightGenericCode> list = isMapper.getGenericCode2(CODE_TYPE_APCUTOFF, CODE_CAT_VOUCHER, new SimpleDateFormat("MM").format(today));
		if (list != null && list.size() > 0) {
			InsightGenericCode code = list.get(0);
			try {
				if (Integer.parseInt(new SimpleDateFormat("dd").format(today)) >= Integer.parseInt(code.getDescription())) {
					Calendar c = Calendar.getInstance();
					c.setTime(today);
					c.add(Calendar.MONTH, 1);
					c.set(Calendar.DATE, 1);
					return c.getTime();
				}
			}
			catch(NumberFormatException nfe) {
			}
		}
		return today;
	}

	private InsightIsVoucher getInsightIsVoucher(InsightIsInvoice inv, String user, Date applyDate) {
		InsightIsVoucher voucher = new InsightIsVoucher();
		voucher.setInvoiceId(inv.getId());
		voucher.setPaymentSeq(NEXT_PAYMENT_SEQ_DEFAULT);
		voucher.setPaymentCode(inv.getPaymentCode());
		voucher.setVoucherNum("");
		voucher.setApplyDate(applyDate);
		voucher.setNotes(VOUCHER_NOTES_DEFAULT);
		voucher.setCreateUser(user);
		voucher.setLastUpdUser(user);
		return voucher;
	}

	private InsightIsApinpcdt getInsightIsApinpcdt(InsightIsInvoice inv, String identifier, String user, InsightIsInvLine line, InsightIsMatchCI matchCi, String debugNum, String trxCtrlNum, Integer trxType, Integer sequenceId, InsightRefVATCode refVATCode, BigDecimal unitPrice, Date dateEntered, String companyCode) {
		InsightIsApinpcdt cdt = new InsightIsApinpcdt();
		cdt.setIsid(inv.getId());
		cdt.setIdentifier(identifier);
		cdt.setLastUpdUser(user);
		InsightPcCostItem ci = null;
		if (matchCi != null && matchCi.getCostItemId() != null)
			ci = costItemMap.get(matchCi.getCostItemId());
		String wONum = null;
		if ("04".equals(debugNum) || "05".equals(debugNum) || "10".equals(debugNum) || "11".equals(debugNum))
			wONum = "";
		else if ("12".equals(debugNum) || "13".equals(debugNum) || "14".equals(debugNum) || "15".equals(debugNum) || "16".equals(debugNum) || "17".equals(debugNum) || "30".equals(debugNum) || "31".equals(debugNum) || "18".equals(debugNum) || "19".equals(debugNum))
			wONum = null;
		else {
			if (ci != null && ci.getBudgetType() != null) {
				if (BUDGET_TYPE_CAPEX.equals(ci.getBudgetType()))
					wONum = ci.getWONum();
				else
					wONum = "";
			}
			// useAliasTaxCode = true;
			if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && !line.getTaxCode().isEmpty()) {
				if ("01".equals(debugNum) || "03".equals(debugNum) || "06".equals(debugNum) || "07".equals(debugNum) || "09".equals(debugNum))
					wONum = "";
			}
		}
		cdt.setWONum(wONum);
		Integer matchCostItemID = null;
		if (matchCi != null && matchCi.getCostItemId() != null && matchCi.getCostItemId().compareTo(new Integer(0)) > 0)
			matchCostItemID = matchCi.getCostItemId();
		String lineComment = "Debug:" + debugNum + ", LineID:" + line.getId() + ", CIID:" + (matchCostItemID == null ? "" : matchCi.getCostItemId());
		cdt.setLineComment(lineComment);
		cdt.setMatchCostItemID(matchCostItemID);
		Integer capexFlag = null;
		if (ci != null && ci.getBudgetType() != null) {
			if (BUDGET_TYPE_CAPEX.equals(ci.getBudgetType()))
				capexFlag = new Integer(1);
			else
				capexFlag = new Integer(0);
		}
		cdt.setCapexFlag(capexFlag);
		cdt.setTrxCtrlNum(trxCtrlNum);
		cdt.setTrxType(trxType);
		cdt.setSequenceId(sequenceId);
		String locationCode = "";
		if ("02".equals(debugNum) || "04".equals(debugNum) || "05".equals(debugNum) || "10".equals(debugNum) || "11".equals(debugNum) || "14".equals(debugNum) || "15".equals(debugNum) || "18".equals(debugNum) || "19".equals(debugNum))
			locationCode = "";
		else if (ci != null)
			locationCode = (ci.getShipToLoc() == null ? "" : ci.getShipToLoc());
		cdt.setLocationCode(locationCode);
		String itemCode = "";
		if (ci != null)
			itemCode = (ci.getItemCode() == null ? "" : ci.getItemCode());
		cdt.setItemCode(itemCode);
		cdt.setQtyOrdered(new BigDecimal(1));
		cdt.setQtyReceived(new BigDecimal(1));
		String taxCode = TAX_CODE_NA;
		if ("02".equals(debugNum) || "08".equals(debugNum) || "13".equals(debugNum) || "17".equals(debugNum) || "31".equals(debugNum))
			taxCode = TAX_CODE_NA;
		else {
			if ("01".equals(debugNum) || "03".equals(debugNum) || "06".equals(debugNum) || "07".equals(debugNum) || "09".equals(debugNum) || "12".equals(debugNum)) {
				if (!line.getTaxCode().isEmpty())
					taxCode = refVATCode.getTaxCode();
				if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && !line.getTaxCode().isEmpty())
					taxCode = refVATCode.getAliasTaxCode();
				else if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && line.getTaxCode().isEmpty() && matchCostItemID == null)
					taxCode = TAX_CODE_NA;
				else if (("06".equals(debugNum) || "07".equals(debugNum) || "09".equals(debugNum)) && line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && line.getTaxCode().isEmpty())
					taxCode = TAX_CODE_NA;
			}
			else if ("04".equals(debugNum) || "05".equals(debugNum) || "10".equals(debugNum) || "11".equals(debugNum) || "14".equals(debugNum) || "15".equals(debugNum) || "16".equals(debugNum) || "30".equals(debugNum))
				taxCode = (refVATCode == null ? "" : refVATCode.getAliasTaxCode());
		}
		cdt.setTaxCode(taxCode);
		String poCtrlNum = "";
		if ("02".equals(debugNum) || "04".equals(debugNum) || "05".equals(debugNum) || "10".equals(debugNum) || "11".equals(debugNum) || "14".equals(debugNum) || "15".equals(debugNum) || "18".equals(debugNum) || "19".equals(debugNum))
			poCtrlNum = "";
		else {
			if (ci != null)
				poCtrlNum = (ci.getPoNum() == null ? "" : ci.getPoNum());
		}
		cdt.setPoCtrlNum(poCtrlNum);
		cdt.setUnitCode(UNIT_CODE_EA);
		cdt.setUnitPrice(unitPrice);
		cdt.setDateEntered(dateEntered);
		String glExpAcct = "";
		if ("02".equals(debugNum))
			glExpAcct = (refVATCode == null ? "" : refVATCode.getNonDeductAccount());
		else if ("04".equals(debugNum) || "10".equals(debugNum) || "14".equals(debugNum) || "18".equals(debugNum))
			glExpAcct = (refVATCode == null ? "" : refVATCode.getTaxAccount());
		else if ("05".equals(debugNum) || "11".equals(debugNum) || "15".equals(debugNum) || "19".equals(debugNum))
			glExpAcct = (refVATCode == null ? "" : refVATCode.getReverseTaxAccount());
		else if ("16".equals(debugNum) || "17".equals(debugNum) || "30".equals(debugNum) || "31".equals(debugNum)) {
			getInvLineGLCode(line.getGlCode(), line.getTaxFlag(), line.getTaxCode(), inv.getSignedCo(), refVATCode == null ? "" : refVATCode.getTaxAccount());
		}
		else {
			if ("01".equals(debugNum) || "03".equals(debugNum) || "06".equals(debugNum) || "09".equals(debugNum)) {
				if (matchCi == null || matchCi.getCostItemId().compareTo(new Integer(0)) == 0)
					glExpAcct = getInvLineGLCode(line.getGlCode(), line.getTaxFlag(), line.getTaxCode(), inv.getSignedCo(), refVATCode == null ? "" : refVATCode.getTaxAccount());
				else
					glExpAcct = getE11GLCode(ci);
			}
			else // 07 & 08 & 12 & 13 only
				glExpAcct = getInvLineGLCode(line.getGlCode(), line.getTaxFlag(), line.getTaxCode(), inv.getSignedCo(), refVATCode == null ? "" : refVATCode.getTaxAccount());
			if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && !line.getTaxCode().isEmpty())
				glExpAcct = refVATCode.getTaxAccount();
			else if (line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && line.getTaxCode().isEmpty() && matchCostItemID == null)
				glExpAcct = getInvLineGLCode(line.getGlCode(), line.getTaxFlag(), line.getTaxCode(), inv.getSignedCo(), refVATCode == null ? "" : refVATCode.getTaxAccount());
			else if (("07".equals(debugNum) || "08".equals(debugNum) || "12".equals(debugNum) || "13".equals(debugNum)) && line.getTaxFlag().compareTo(TRANSACTION_COST_TAX) == 0 && line.getTaxCode().isEmpty())
				glExpAcct = getInvLineGLCode(line.getGlCode(), line.getTaxFlag(), line.getTaxCode(), inv.getSignedCo(), refVATCode == null ? "" : refVATCode.getTaxAccount());
		}
		cdt.setGlExpAcct(glExpAcct);
		if ("04".equals(debugNum) || "05".equals(debugNum) || "10".equals(debugNum) || "11".equals(debugNum) || "14".equals(debugNum) || "15".equals(debugNum) || "18".equals(debugNum) || "19".equals(debugNum))
			cdt.setLineDesc(refVATCode.getEnglishName());
		else
			cdt.setLineDesc(line.getDescription());
		cdt.setPoOrigFlag(new Boolean (true));
		cdt.setRecCompanyCode(companyCode);
		cdt.setOrgId(companyCode);
		cdt.setBulkFlag(new Integer(0));
		if ("08".equals(debugNum) || "13".equals(debugNum) || "17".equals(debugNum) || "31".equals(debugNum))
			cdt.setQtyReturned(new BigDecimal(1));
		else
			cdt.setQtyReturned(new BigDecimal(0));
		cdt.setQtyPrevReturned(new BigDecimal(0));
		cdt.setApprovalCode(" ");
		cdt.setReturnCode(" ");
		cdt.setCode1099(" ");
		cdt.setAmtDiscount(new BigDecimal(0));
		cdt.setAmtFreight(new BigDecimal(0));
		cdt.setAmtTax(new BigDecimal(0));
		cdt.setAmtMisc(new BigDecimal(0));
		cdt.setCalcTax(new BigDecimal(0));
		cdt.setNewGlExpAcct(" ");
		cdt.setRmaNum(" ");
		cdt.setReferenceCode(" ");
		cdt.setNewReferenceCode(" ");
		cdt.setAmtNonrecoverableTax(new BigDecimal(0));
		cdt.setAmtTaxDet(new BigDecimal(0));
		Integer companyId = null;
		try {
			companyId = Integer.parseInt(companyCode);
		}
		catch(NumberFormatException nfe) {
		}
		cdt.setCompanyId(companyId);
		cdt.setAmtExtended(unitPrice);
		cdt.setSerialId(sequenceId);
		cdt.setNewRecCompanyCode(" ");
		return cdt;
	}

	private String getInvLineGLCode(String glCode, Integer taxFlag, String taxCode, Integer signedCo, String taxAccount) {
		String code = glCode;
		if (isTrxCodeMap == null) {
			isTrxCodeMap = new HashMap<String, String>();
			List<InsightGenericCode> list = isMapper.getGenericCode1(CODE_TYPE_SYS_DEFAULT, CODE_CAT_IS_TRX_CODE);
			if (list != null) {
				for (InsightGenericCode genericCode : list)
					isTrxCodeMap.put(genericCode.getCodeValue() + "," + genericCode.getSequence(), genericCode.getDescription());
			}
		}
		String isTrxCodeGLCode = isTrxCodeMap.get("" + taxFlag + "," + signedCo);
		if (isTrxCodeGLCode != null)
			code = isTrxCodeGLCode;
		else {
			isTrxCodeGLCode = isTrxCodeMap.get("" + taxFlag + ",0");
			if (isTrxCodeGLCode != null)
				code = isTrxCodeGLCode;
		}
		if (taxFlag.compareTo(TRANSACTION_COST_TAX) == 0 && taxCode != null && !taxCode.isEmpty())
			code = taxAccount;
		return code;
	}

	private String getE11GLCode(InsightPcCostItem ci) {
		if (ci == null)
			return "";
		String code = "";
		if (BUDGET_TYPE_CAPEX.equals(ci.getBudgetType())) {
			if ("".equals(E11_ASSET_MGMT_GL_CODE))
				E11_ASSET_MGMT_GL_CODE = isMapper.getE11AssetMgmtGLCode();
			code = E11_ASSET_MGMT_GL_CODE;
		}
		if ("".equals(code)) {
			if (ci.getGlCode() != null && !ci.getGlCode().isEmpty()) {
				String gl = ci.getGlCode().replace("-", "");
				gl = gl.replace("|", "");
				if (gl.length() >= 9) {
					code = gl.substring(0, 5) + "|" + gl.substring(5, 9) + "|" + ci.getCostCat();
					if ((ci.getCcc() != null && !ci.getCcc().isEmpty()) || (ci.getCostSubCat() != null && !ci.getCostSubCat().isEmpty()) || (ci.getCostType() != null && !ci.getCostType().isEmpty())) {
						code = code + "|";
						if (ci.getCcc() != null && !ci.getCcc().isEmpty())
							code = code + ci.getCcc();
						code = code + "|";
						if (ci.getCostSubCat() != null && !ci.getCostSubCat().isEmpty())
							code = code + ci.getCostSubCat();
						code = code + "|";
						if (ci.getCostType() != null && !ci.getCostType().isEmpty())
							code = code + ci.getCostType();
					}
				}
			}
		}
		return code;
	}

	private InsightIsApinpchg getInsightIsApinpchg(InsightIsInvoice inv, String identifier, String user, Integer voucherId, String trxCtrlNum, Integer trxType, String docCtrlNum, String userTrxTypeCode, String vendOrderNum, Date applyDate, Date today, String locationCode, String companyCode, String applyToNum, Integer holdFlag, BigDecimal totalAmount) {
		InsightIsApinpchg chg = new InsightIsApinpchg();
		chg.setIsid(inv.getId());
		chg.setIdentifier(identifier);
		chg.setLastUpdUser(user);
		chg.setVoucherId(voucherId);
		chg.setTrxCtrlNum(trxCtrlNum);
		chg.setTrxType(trxType);
		chg.setDocCtrlNum(docCtrlNum);
		chg.setUserTrxTypeCode(userTrxTypeCode);
		chg.setVendOrderNum(vendOrderNum);
		chg.setDateApplied(applyDate);
		chg.setDateAging(inv.getInvoiceDate());
		chg.setDateDue(inv.getDueDate());
		chg.setDateDoc(inv.getInvoiceDate());
		chg.setDateEntered(today);
		chg.setDateReceived(today);
		chg.setDateRequired(today);
		chg.setDateDiscount(inv.getDueDate());
		chg.setPostingCode(POSTING_CODE_APCA01);
		chg.setVendorCode(inv.getVendorCode());
		chg.setPayToCode(inv.getPaytoCode());
		chg.setBranchCode(BRANCH_CODE_NA);
		chg.setClassCode(CLASS_CODE_OP_OTHER);
		chg.setTermsCode(inv.getPaymentTerm());
		chg.setTaxCode(TAX_CODE_NA);
		chg.setLocationCode(locationCode);
		chg.setPaymentCode(inv.getPaymentCode());
		chg.setDocDesc(inv.getInvoiceNum());
		chg.setCompanyCode(companyCode);
		chg.setNatCurCode(inv.getCurrency());
		chg.setRateTypeHome(RATE_TYPE_BUY);
		chg.setRateTypeOper(RATE_TYPE_BUY);
		chg.setOrgId(companyCode);
		chg.setApplyToNum(applyToNum);
		chg.setPoCtrlNum("");
		chg.setTicketNum("");
		chg.setApprovalCode(APPROVAL_CODE_NA);
		chg.setCommenCode(" ");
		chg.setFobCode(" ");
		chg.setRecurringCode(" ");
		chg.setTimesAccrued(new Integer(0));
		chg.setDropShipFlag(new Integer(0));
		chg.setHoldFlag(holdFlag);
		chg.setAddCostFlag(new Integer(0));
		chg.setApprovalFlag(new Integer(0));
		chg.setRecurringFlag(new Integer(0));
		chg.setOneCheckFlag(new Integer(0));
		chg.setAmtFreight(new BigDecimal(0));
		chg.setAmtMisc(new BigDecimal(0));
		chg.setAmtPaid(new BigDecimal(0));
		chg.setAmtRestock(new BigDecimal(0));
		chg.setAmtTaxIncluded(new BigDecimal(0));
		chg.setFrtCalcTax(new BigDecimal(0));
		chg.setHoldDesc(" ");
		chg.setIntercompanyFlag(new Integer(0));
		chg.setCmsFlag(new Integer(0));
		chg.setBatchCode("");
		chg.setAccrualFlag(new Integer(0));
		chg.setPostedFlag(new Boolean(false));
		chg.setOneTimeVendFlag(new Integer(0));
		chg.setAmtGross(totalAmount);
		chg.setAmtDiscount(new BigDecimal(0));
		chg.setAmtTax(new BigDecimal(0));
		chg.setAmtNet(totalAmount);
		chg.setAmtDue(totalAmount);
		chg.setUserId(new Integer(0));
		chg.setNextSerialId(new Integer(0));
		chg.setProcessGroupNum("");
		chg.setNetOriginalAmt(totalAmount);
		return chg;
	}
*/
	private EpicorAPInvoiceHeader convert(InsightIsApinpchg header) {
		EpicorAPInvoiceHeader request = new EpicorAPInvoiceHeader();
		request.setCompany(header.getCompanyCode());
		request.setInvoiceNum(header.getDocCtrlNum());
		List<EpicorVendor> vendors = vendorSvcClient.listByVendorId(header.getCompanyCode(), header.getVendorCode());
		String vendorTermsCode = "";
		if (vendors != null && vendors.size() > 0) {
			request.setVendorNum(vendors.get(0).getVendorNum());
			header.setVendorNum(request.getVendorNum());
			vendorTermsCode = vendors.get(0).getTermsCode();
		}
		if (header.getTrxType() != null) {
			if (header.getTrxType().intValue() == VOUCHER)
				request.setDebitMemo(new Boolean(false));
			else if (header.getTrxType().intValue() == DEBIT_MEMO)
				request.setDebitMemo(new Boolean(true));
		}
		request.setApplyDate(header.getDateApplied());
		request.setDueDate(header.getDateDue());
		if (!"".equals(header.getTermsCode().trim()))
			request.setTermsCode(header.getTermsCode());
		else
			request.setTermsCode(vendorTermsCode);
		request.setDescription(header.getDocDesc());
		request.setInvoiceDate(header.getDateDoc());
		request.setCurrencyCode(header.getNatCurCode());
		request.setEntryPerson(header.getLastUpdUser());
		request.setInvoiceComment(header.getInvoiceComment());
		request.setPayMethodName(header.getPaymentCode());
		request.setScrDocInvoiceVendorAmt(header.getNetOriginalAmt());
//		if (HANDSHAKE_WAY_APINVOICES.equals(handshakeWay) || !request.getDebitMemo())
		if (!request.getDebitMemo())
			request.setScrInvoiceVendorAmt(header.getNetOriginalAmt());
		request.setTaxRegionCode(header.getTaxCode());
		request.setScrDocTotInvoiceAmt(header.getAmtTax());
		request.setTaxAmt(header.getAmtTax());
		request.setReadyToCalc(false);
		if (HANDSHAKE_WAY_UPDATEMASTER.equals(handshakeWay)) {
			request.setDocInvoiceVariance(header.getNetOriginalAmt().multiply(new BigDecimal (-1)));
			request.setRpt1InvoiceVariance(header.getNetOriginalAmt().multiply(new BigDecimal (-1)));
			request.setRpt1ScrInvoiceVendorAmt(header.getNetOriginalAmt());
		}
		return request; 
	}

	private EpicorLegalNumRequest convert(EpicorAPInvoiceHeader header) {
		EpicorLegalNumRequest request = new EpicorLegalNumRequest();
		request.setInGroupID(header.getGroupID());
		request.setInVendor(header.getVendorNum());
		request.setInInvNum(header.getInvoiceNum());
		request.setDs(new EpicorLegalNumDsIn());
		request.getDs().setLegalNumGenOpts(new ArrayList<EpicorLegalNumGenOpts>());
		return request;
	}

	private List<EpicorAPInvoiceDetail> convert(EpicorAPInvoiceHeader header, List<InsightIsApinpcdt> details, int times) {
		List<EpicorAPInvoiceDetail> request = null;
		if (details != null) {
			request = new ArrayList<EpicorAPInvoiceDetail>();
			for (int i = 0; i < details.size(); i ++) {
				if (times > 0 && (i < (times - 1) * LINE_ITEMS_BATCH_SIZE || i >= times * LINE_ITEMS_BATCH_SIZE))
					continue;
				InsightIsApinpcdt apinpcdt = details.get(i);
				EpicorAPInvoiceDetail detail = convert(header, apinpcdt, i + 1);
				request.add(detail);
			}
		}
		return request;
	}

	private EpicorAPInvoiceDetail convert(EpicorAPInvoiceHeader header, InsightIsApinpcdt apinpcdt, int invoiceLine) {
		EpicorAPInvoiceDetail detail = new EpicorAPInvoiceDetail();
		detail.setCompany(header.getCompany());
		detail.setVendorNum(header.getVendorNum());
		detail.setInvoiceNum(header.getInvoiceNum());
		detail.setInvoiceLine(invoiceLine);
		if (!lineTypeAsset.equals("") && !assetGlcode.equals("") && fixAssetCoCodes.contains(header.getCompany()) && apinpcdt.getCapexFlag() != null && apinpcdt.getCapexFlag().intValue() == 1)
			detail.setLineType(lineTypeAsset);
		else
			detail.setLineType(lineTypeMiscellaneousBilling);
		detail.setGLAccount(apinpcdt.getGlExpAcct());
		detail.setDescription(apinpcdt.getLineDesc());
		detail.setPUM("EA");
		detail.setDocScrUnitCost(apinpcdt.getUnitPrice());
		detail.setScrUnitCost(apinpcdt.getUnitPrice());
		if (HANDSHAKE_WAY_UPDATEMASTER.equals(handshakeWay)) {
			BigDecimal bookCurrencyPrice = apinpcdt.getUnitPrice();
			if (header.getExchangeRate() != null) {
				if ("JPY".equals(header.getCurrencyCode()) || "KRW".equals(header.getCurrencyCode()))
					generalDecimals = 0;
				if (usdBaseCompanySet.contains(header.getCompany())) {
					bookCurrencyPrice = apinpcdt.getUnitPrice().multiply(new BigDecimal(1).divide(header.getExchangeRate(), 12, BigDecimal.ROUND_HALF_UP));
					logger.debug(".......... 1. bookCurrencyPrice: " + bookCurrencyPrice + " ..........");
				}
				else {
					bookCurrencyPrice = apinpcdt.getUnitPrice().multiply(header.getExchangeRate());
					logger.debug(".......... 2. bookCurrencyPrice: " + bookCurrencyPrice + " ..........");
				}
				bookCurrencyPrice = bookCurrencyPrice.setScale(generalDecimals, BigDecimal.ROUND_HALF_EVEN);
			}
			detail.setUnitCost(bookCurrencyPrice);
			detail.setDocUnitCost(apinpcdt.getUnitPrice());
			detail.setDocDspLineTotal(apinpcdt.getUnitPrice());
			detail.setDocGLLineTotal(apinpcdt.getUnitPrice());
			detail.setDocLineExpenses(apinpcdt.getUnitPrice());
			detail.setDocLineSubtotal(apinpcdt.getUnitPrice());
			detail.setDocLineTotal(apinpcdt.getUnitPrice());
			detail.setDspLineTotal(bookCurrencyPrice);
			detail.setGLLineTotal(bookCurrencyPrice);
			detail.setLineExpenses(bookCurrencyPrice);
			detail.setLineSubtotal(bookCurrencyPrice);
			detail.setLineTotal(bookCurrencyPrice);
			detail.setScrExtCost(bookCurrencyPrice);
			detail.setScrDocExtCost(apinpcdt.getUnitPrice());
			detail.setCurrencyCode(header.getCurrencyCode());
			detail.setDebitMemo(header.getDebitMemo());
			detail.setRpt1DspLineTotal(bookCurrencyPrice);
			detail.setRpt1GLLineTotal(bookCurrencyPrice);
			detail.setRpt1LineExpenses(bookCurrencyPrice);
			detail.setRpt1LineSubTotal(bookCurrencyPrice);
			detail.setRpt1LineTotal(bookCurrencyPrice);
			detail.setRpt1ScrExtCost(bookCurrencyPrice);
			detail.setRpt1ScrUnitCost(bookCurrencyPrice);
			if (header.getRpt1ScrInvoiceVendorAmt() != null) {
				if (header.getRpt1ScrInvoiceVendorAmt().compareTo(new BigDecimal(0)) == 0 || apinpcdt.getUnitPrice().compareTo(new BigDecimal(0)) == 0)
					detail.setRpt1UnitCost(new BigDecimal(0));
				else {
					if (header.getScrDocInvoiceVendorAmt().compareTo(new BigDecimal(0)) == 0)
						detail.setRpt1UnitCost(new BigDecimal(0));
					else {
						BigDecimal rpt1UnitCost = header.getRpt1ScrInvoiceVendorAmt().multiply(apinpcdt.getUnitPrice()).divide(header.getScrDocInvoiceVendorAmt(), 5, BigDecimal.ROUND_HALF_UP);
						rpt1UnitCost = rpt1UnitCost.setScale(generalDecimals, BigDecimal.ROUND_HALF_EVEN);
						detail.setRpt1UnitCost(rpt1UnitCost);
					}
				}
			}
			detail.setScrUnitCost(bookCurrencyPrice);
		}
		detail.setScrOurQty(apinpcdt.getQtyReceived());
		detail.setScrVendorQty(apinpcdt.getQtyReceived());
		detail.setPartNum(apinpcdt.getWONum());
		detail.setTaxCatID(apinpcdt.getTaxCode());
		detail.setVenPartNum(apinpcdt.getPoCtrlNum());
		detail.setLineComment(lineCommentRemoveDebug(apinpcdt.getLineComment()));
		logger.debug(detail.toString());
		return detail;
	}

	private EpicorAPInvoiceDetail convertForUpdate(String company, Integer vendorNum, String invoiceNum, Integer invoiceLine, InsightIsApinpcdt cdt) {
		EpicorAPInvoiceDetail detail = new EpicorAPInvoiceDetail();
		detail.setCompany(company);
		detail.setVendorNum(vendorNum);
		detail.setInvoiceNum(invoiceNum);
		detail.setInvoiceLine(invoiceLine);
		if (!lineTypeAsset.equals("") && !assetGlcode.equals("") && fixAssetCoCodes.contains(company) && cdt.getCapexFlag() != null && cdt.getCapexFlag().intValue() == 1)
			detail.setLineType(lineTypeAsset);
		else
			detail.setLineType(lineTypeMiscellaneousBilling);
		detail.setDocInTaxAmt(cdt.getAmtTax());
		detail.setDocScrTotalTax(cdt.getAmtTax());
		detail.setInTaxAmt(cdt.getAmtTax());
		detail.setTotalTax(cdt.getAmtTax());
		detail.setDocTotalTax(cdt.getAmtTax());
		detail.setScrTotalTax(cdt.getAmtTax());
		return detail;
	}
/*
	private String formatGlcode(String in) {
		if (in == null)
			return null;
		if (in.indexOf("|") != -1)
			return in;
		if (in.length() == 18)
			return in.substring(0,5) + "|" + in.substring(5,9) + "|" + in.substring(9);
		return in;
	}

	private String formatGlcode(String in, String coa) {
		if (in == null || coa == null)
			return null;
		if ("N/A".equals(coa))
			return in;
		String result = "";
		String [] segments = coa.split("\\|");
		String [] array = in.split("\\|");
		for (int i = 0; i < segments.length; i ++) {
			if (i >= array.length || array[i].length() == 0)
				result = result + (i == 0 ? "" : "|") + segments[i];
			else
				result = result + (i == 0 ? "" : "|") + array[i];
		}
		return result;
	}

	private String formatGlcode(String in, String coa, String[] starting) {
		if (in == null)
			return null;
		if (in.length() == 0 || coa == null || starting == null)
			return in;
		String result = "";
		boolean match = false;
		String [] inSegments = in.split("\\|");
		String [] coaSegments = coa.split("\\|");
		for (String s : starting) {
			if (s.length() > 0 && inSegments [0].length() >= s.length() && s.equals(inSegments [0].substring(0, s.length()))) {
				result = inSegments [0];
				for (int i = 1; i < coaSegments.length; i ++)
					result = result + "|" + coaSegments[i];
				match = true;
				break;
			}
		}
		if (!match) {
			for (int i = 0; i < coaSegments.length; i ++) {
				if (i >= inSegments.length || inSegments[i].length() == 0)
					result = result + (i == 0 ? "" : "|") + coaSegments[i];
				else
					result = result + (i == 0 ? "" : "|") + inSegments[i];
			}
		}
		return result;
	}
*/
	private String formatGlcode(String in, String[] starting) {
		if (in == null)
			return null;
		if (in.length() == 0 || starting == null)
			return in;
//		if (in.length() == 18)
//			return in.substring(0,5) + "|" + in.substring(5,9) + "|" + in.substring(9);
//		if (in.length() == 20 && in.indexOf("-") == 5 && in.indexOf("-", 6) == 10)
//			return in.replace("-", "|");
		String result = "";
		boolean match = false;
		String [] inSegments = in.split("\\|");
		for (String s : starting) {
			if (s.length() > 0 && inSegments [0].length() >= s.length() && s.equals(inSegments [0].substring(0, s.length()))) {
				result = inSegments [0];
				if (inSegments.length > 1)
					result = result + "|" + "0000";
				if (inSegments.length > 2)
					result = result + "|" + "000000000";
				match = true;
				break;
			}
		}
		if (!match)
			result = in;
		return result;
	}

	private String findCIID(List<InsightIsApinpcdt> details, Integer invoiceLine) {
		String costItemID = "";
		try {
			InsightIsApinpcdt apinpcdt = details.get(invoiceLine - 1);
			String lineComment = apinpcdt.getLineComment();
			if (lineComment == null)
				return "";
			String [] array = lineComment.split(",");
			for (String str : array) {
				if (str.trim().startsWith("CIID:")) {
					String [] arr = str.split(":");
					if (arr.length > 1)					
						return arr[1].trim();
				}
			}
		}
		catch (Exception e) {
		}
		return costItemID;
	}

	private String lineCommentRemoveDebug(String lineComment) {
		if (lineComment == null)
			return null;
		String out = lineComment;
		int index = lineComment.indexOf ("LineID:");
		if (index > -1)
			out = lineComment.substring(index);
		return out;
	}

	public void retrieveServOrderIsList() {
		List<InsightInterCoInvcCreditRpt> rptList = isMapper.getInvcCreditRptIsList();
		for (InsightInterCoInvcCreditRpt rpt : rptList) {
			List<InsightInterCoServOrderIs> isList = isMapper.getInterCoServOrderIsList(rpt.getInvcLegalNo());
			logger.debug("InvcLegalNo: " + rpt.getInvcLegalNo() + ", isList: " + (isList == null ? "NULL" : "size - " + isList.size()));
			if (isList == null || isList.size() == 0) {
				try {
					InsightInterCoServOrderIs is = new InsightInterCoServOrderIs();
					is.setInvcLegalNo(rpt.getInvcLegalNo());
					is.setInvoiceId(Integer.parseInt(rpt.getIsNo()));
					isMapper.insertInterCoServOrderIs(is);
					InsightInterCoServOrderIsLine line = new InsightInterCoServOrderIsLine();
					line.setInterCoServOrderIsId(is.getId());
					line.setInterCoInvcCreditRptId(rpt.getId());
					isMapper.insertInterCoServOrderIsLine(line);
				}
				catch (NumberFormatException nfe) {
					logger.error("Invalid IS number found: (" + rpt.getIsNo() + ")");
				}
			}
			else {
				InsightInterCoServOrderIsLine line = new InsightInterCoServOrderIsLine();
				line.setInterCoServOrderIsId(isList.get(0).getId());
				line.setInterCoInvcCreditRptId(rpt.getId());
				isMapper.insertInterCoServOrderIsLine(line);
			}
		}
		updateServOrderIsStatus();
	}

	public void updateServOrderIsStatus() {
		List<InsightInterCoServOrderIs> isList = isMapper.getInterCoServOrderIsList(null);
		for (InsightInterCoServOrderIs is : isList) {
			InsightIsInvoice invoice = isMapper.getInsightIsInvoice(is.getInvoiceId());
			if (invoice != null) {
				is.setInvoiceAmount(invoice.getInvoiceAmount());
				is.setInvoiceStatus(invoice.getInvoiceStatus());
				is.setInvCurrentStep(invoice.getInvCurrentStep());
				is.setSignedCo(invoice.getSignedCo());
				is.setCurrency(invoice.getCurrency());
				BigDecimal matchedAmount = isMapper.getIsMatchedAmount(is.getInvoiceId());
				if (matchedAmount == null)
					matchedAmount = new BigDecimal(0);
				BigDecimal unmatchedAmount = invoice.getInvoiceAmount().subtract(matchedAmount);
				logger.debug("IS" + is.getInvoiceId() + " unmatchedAmount: " + unmatchedAmount + ", invCurrentStep: " + invoice.getInvCurrentStep());
				is.setUnmatchedAmount(unmatchedAmount);
				isMapper.updateInterCoServOrderIs(is);
			}
		}
	}

	@Override
	public void importInvoice(String identifier) {
		logger.debug("========== importInvoice - identifier: " + identifier + " ==========");
		boolean confirmImport = false;
		if (identifier != null && identifier.length() > 0) {
			char firstChar = identifier.charAt(0);
			if ('@' == firstChar) {
				confirmImport = true;
				identifier = identifier.substring(1);
			}
		}
		List<InsightIsInvoiceUpload> unprocessedList = isMapper.getUnprocessedRecords(identifier);
		if (unprocessedList != null && unprocessedList.size() > 0) {
			String creator = "";
			int index = identifier.indexOf("-");
			if (index > 0)
				creator = identifier.substring(0, index);
			List<InsightCoEntities> coList = isMapper.getAllCoCodes();
			if (coList != null) {
				signedCoMap = new HashMap<String, Integer>();
				for (InsightCoEntities co : coList)
					signedCoMap.put(co.getCoCode(), co.getSignedCo());
			}
			List<String> vendorList = isMapper.getAllVendors();
			if (vendorList != null) {
				vendorSet = new HashSet<String>();
				for (String vendor : vendorList)
					vendorSet.add(vendor);
			}
			List<InsightEpicorPayMethod> pmList = isMapper.getAllPayMethods();
			if (pmList != null) {
				companyPayMethodSet = new HashSet<String>();
				for (InsightEpicorPayMethod pm : pmList)
					companyPayMethodSet.add(pm.getCompany() + "," + pm.getName());
			}
			List<String> currencyList = isMapper.getAllCurrencies();
			if (currencyList != null) {
				currencySet = new HashSet<String>();
				for (String currency : currencyList)
					currencySet.add(currency);
			}
			List<InsightRefVATCode> taxCodeList = isMapper.getTaxCodeList(null);
			if (taxCodeList != null) {
				taxesCodeMap1 = new HashMap<String, InsightRefVATCode>();
				taxesCodeMap2 = new HashMap<Integer, List<InsightRefVATCode>>();
				for (InsightRefVATCode taxCode : taxCodeList) {
					taxesCodeMap1.put(taxCode.getSignedCo() + "," + taxCode.getTaxCode(), taxCode);
					List<InsightRefVATCode> list = taxesCodeMap2.get(taxCode.getSignedCo()); 
					if (list == null)
						list = new ArrayList<InsightRefVATCode>();
					list.add(taxCode);
					taxesCodeMap2.put(taxCode.getSignedCo(), list);
				}
			}
			List<GenerateIsRequest> requestList = validateInput(creator, unprocessedList);
			if (confirmImport && requestList != null) {
				String defaultGLCode = isMapper.getDefaultGLCode();
				defaultGLCode = formatAccCode(defaultGLCode);
				logger.debug("========== requestList.size: " + requestList.size() + " ==========");
				for (GenerateIsRequest request : requestList) {
//					logger.debug("========== 1. nettingFlag(request): " + request.getNettingFlag() + " ==========");
					InsightIsInvoice inv = getInsightIsInvoice(request);
					inv.setInsert(true);
//					logger.debug("========== 2. nettingFlag(inv): " + inv.getNettingFlag() + " ==========");
					isMapper.updateTblISInvoice(inv);
					Integer id = inv.getId();
					logger.debug("id: " + id);
					List<InsightPcActFlow> actFlowList = getInsightPcActFlowList(id, request);
					if (actFlowList != null) {
						for (InsightPcActFlow actFlow : actFlowList)
							isMapper.insertTblPCActFlow(actFlow);
					}
//					isMapper.insertTblPCEventLog(getInsightPcEventLog(id, request.getCreator()));
					List<InsightIsInvLine> invLineList = getInsightIsInvLine(request);
					if (invLineList != null) {
						for (InsightIsInvLine invLine : invLineList) {
							invLine.setInsert(true);
							invLine.setInvoiceId(id);
							invLine.setGlCode(defaultGLCode);
							isMapper.updateTblISInvLine(invLine);
						}
					}
					for (GenerateIsRequestItem reqItem : request.getLineItems())
						isMapper.logTblISInvoiceUpload(PROCESS_STATE_IMPORT_COMPLETE, "Import Complete", id, reqItem.getInvoiceUploadId());
				}
			}
			if (!confirmImport)
				isMapper.updateTblISInvoiceUploadProcessDate(identifier);
		}
	}

	private List<GenerateIsRequest> validateInput(String creator, List<InsightIsInvoiceUpload> inList) {
		boolean hasError = false;
		List<GenerateIsRequest> outList = new ArrayList<GenerateIsRequest>();
		if (inList != null && inList.size() > 0) {
			boolean first = true;
			boolean invoiceHasTaxInfo = false;
			String dateFormat = "yyyy-MM-dd";
			GenerateIsRequest req = new GenerateIsRequest();
			Integer signedCo = 0;
			String userSignedCompany = isMapper.getUserSignedCompany(creator);
			BigDecimal totalCalculatedTaxAmount = new BigDecimal(0);
			for (InsightIsInvoiceUpload in : inList) {
				logger.debug("========== id: " + in.getId() + ", record date: " + in.getRecordDate() + " ==========");
				String errorMsg = "";
				if (!(CommonUtil.isEmpty(in.getChargeToCompany()) && CommonUtil.isEmpty(in.getVendor()) && CommonUtil.isEmpty(in.getPayTo()) && CommonUtil.isEmpty(in.getPaymentType()) && CommonUtil.isEmpty(in.getInvoiceNumber()) && CommonUtil.isEmpty(in.getInvoiceReceiveDate()) && CommonUtil.isEmpty(in.getInvoiceDate()) && CommonUtil.isEmpty(in.getPaymentDueDate()) && CommonUtil.isEmpty(in.getCurrency()) && CommonUtil.isEmpty(in.getInvoiceAmount()) && CommonUtil.isEmpty(in.getTotalTaxAmount()))) {
					logger.debug("========== header ==========");
					if (first)
						first = false;
					else {
						if (invoiceHasTaxInfo)
							handleTaxInfo(req, (req.getTotalTaxAmount() != null && totalCalculatedTaxAmount.compareTo(new BigDecimal(0)) == 0) ? req.getTotalTaxAmount() : totalCalculatedTaxAmount);
						outList.add(req);
						invoiceHasTaxInfo = false;
						totalCalculatedTaxAmount = new BigDecimal(0);
						req = new GenerateIsRequest();
					}
					req.setCreator(creator);
					req.setLineItems(new ArrayList<GenerateIsRequestItem>());
					signedCo = signedCoMap.get(in.getChargeToCompany());
					if (signedCo == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Charge To Company invalid"; 
					else {
						if (userSignedCompany == null)
							errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Charge To  Company invalid"; 
						else if (!"ALL".equals(userSignedCompany)) {
							userSignedCompany = "," + userSignedCompany + ",";
							if (userSignedCompany.indexOf("," + signedCo + ",") < 0)
								errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Charge To Company  invalid"; 
						}
						req.setChargeToCompany(signedCo);
					  if (!CommonUtil.isEmpty(in.getPaymentType())) {
						if (!companyPayMethodSet.contains(in.getChargeToCompany() + "," + in.getPaymentType()))
							errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Payment Type invalid";
						else
							req.setPaymentType(in.getPaymentType());
					  }
					}
					req.setNettingFlag(NETTING_FLAG_NO);
					if (!vendorSet.contains(in.getVendor()))
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Vendor invalid";
					else
						req.setVendor(in.getVendor());
					req.setPayTo(in.getPayTo());
					if (CommonUtil.isEmpty(in.getInvoiceNumber()))
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Invoice Number invalid";
					else
						req.setInvoiceNumber(in.getInvoiceNumber());
					Date invoiceReceiveDate = str2Date(in.getInvoiceReceiveDate(), dateFormat);
					if (invoiceReceiveDate == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Invoice Receive Date invalid";
					else
						req.setInvoiceReceiveDate(invoiceReceiveDate);
					Date invoiceDate = str2Date(in.getInvoiceDate(), dateFormat);
					if (invoiceDate == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Invoice Date invalid";
					req.setInvoiceDate(invoiceDate);
					Date paymentDueDate = str2Date(in.getPaymentDueDate(), dateFormat);
					if (paymentDueDate == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Payment Due Date invalid";
					req.setPaymentDueDate(paymentDueDate);
					if (!currencySet.contains(in.getCurrency()))
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Currency invalid";
					else
						req.setCurrency(in.getCurrency());
					BigDecimal invoiceAmount = str2BigDecimal(in.getInvoiceAmount());
					if (invoiceAmount == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Invoice Amount invalid";
					else
						req.setInvoiceAmount(invoiceAmount);
					if (!CommonUtil.isEmpty(in.getTotalTaxAmount())) {
						BigDecimal totalTaxAmount = str2BigDecimal(in.getTotalTaxAmount());
						if (totalTaxAmount == null)
							errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Total Tax Amount invalid";
						else
							req.setTotalTaxAmount(totalTaxAmount);
					}
					if (errorMsg.length() == 0) {
						Integer similarInvoiceID = isMapper.getSimilarLatestInvoiceID(signedCo, in.getVendor(), in.getCurrency());
						logger.debug("========== (header) errorMsg length 0 - similarInvoiceID: " + similarInvoiceID + " ==========");
						if (similarInvoiceID != null) {
							InsightIsInvoice inv = isMapper.getInsightIsInvoice(similarInvoiceID);
							if (inv != null) {
								req.setPaymentType(inv.getPaymentCode());
								req.setNettingFlag(inv.getNettingFlag());
							}
							logger.debug("========== paymentType: " + req.getPaymentType() + " ==========");
							List<InsightPcActFlow> actFlowList = isMapper.getInsightPcActFlowByInvoiceID(similarInvoiceID.toString());
							if (actFlowList != null) {
								logger.debug("========== (header) size: " + actFlowList.size() + " ==========");
								for (InsightPcActFlow actFlow : actFlowList) {
									if (!CommonUtil.isEmpty(actFlow.getActionUser()) && !CommonUtil.isEmpty(actFlow.getRole())) {
										logger.debug("========== (header) actionUser: " + actFlow.getActionUser() + ", role: " + actFlow.getRole() + " ==========");
										if (INVOICE_ROLE_CN_VERIFIER.equals(actFlow.getRole()))
											req.setCnVerifier(actFlow.getActionUser());
										else if (INVOICE_ROLE_FUNCTIONAL_VERIFIER.equals(actFlow.getRole()))
											req.setFunctionalVerifier(actFlow.getActionUser());
										else if (INVOICE_ROLE_PAYMENT_PROCESSOR.equals(actFlow.getRole()))
											req.setPaymentProcessor(actFlow.getActionUser());
										else if (INVOICE_ROLE_VOUCHER_PROCESSOR.equals(actFlow.getRole()))
											req.setVoucherProcessor(actFlow.getActionUser());
									}
								}
							}
						}
					}
					logger.debug("========== (header) errorMsg: " + errorMsg + ", CNV: " + req.getCnVerifier() + ", FV: " + req.getFunctionalVerifier() + ", PP: " + req.getPaymentProcessor() + ", VP: " + req.getVoucherProcessor() + " ==========");
				}
				boolean lineHasTaxInfo = false;
				GenerateIsRequestItem reqItem = new GenerateIsRequestItem();
				reqItem.setInvoiceUploadId(in.getId());
				if (CommonUtil.isEmpty(in.getItemDescription()))
					errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Item Description invalid";
				else
					reqItem.setItemDescription(in.getItemDescription());
				if (!CommonUtil.isEmpty(in.getPeriodFrom())) {
					Date periodFrom = str2Date(in.getPeriodFrom(), dateFormat);
					if (periodFrom == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Period From invalid";
					else
						reqItem.setPeriodFrom(periodFrom);
				}
				if (!CommonUtil.isEmpty(in.getPeriodTo())) {
					Date periodTo = str2Date(in.getPeriodTo(), dateFormat);
					if (periodTo == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Period To invalid";
					else
						reqItem.setPeriodTo(periodTo);
				}
				if (!CommonUtil.isEmpty(in.getQuantity())) {
					BigDecimal quantity = str2BigDecimal(in.getQuantity());
					if (quantity == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Quantity invalid";
					else
						reqItem.setQuantity(quantity);
				}
				reqItem.setVendorReference(in.getVendorReference());
				reqItem.setPoNumber(in.getPoNumber());
				BigDecimal chargedAmount = str2BigDecimal(in.getChargedAmount());
				if (chargedAmount == null)
					errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Charged Amount invalid";
				else
					reqItem.setChargedAmount(chargedAmount);
				if (!CommonUtil.isEmpty(in.getDisputeAmount())) {
					BigDecimal disputeAmount = str2BigDecimal(in.getDisputeAmount());
					if (disputeAmount == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Dispute Amount invalid";
					else
						reqItem.setDisputeAmount(disputeAmount);
				}
				if (!CommonUtil.isEmpty(in.getTransactionCost())) {
					Integer transactionCost = str2Integer(in.getTransactionCost());
					if (transactionCost == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Transaction Cost invalid";
					else
						reqItem.setTransactionCost(transactionCost);
				}
				if (!CommonUtil.isEmpty(in.getTaxCode())) {
					if (!taxesCodeMap1.containsKey(signedCo + "," + in.getTaxCode()))
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Tax Code invalid";
					else {
						reqItem.setTaxCode(in.getTaxCode());
						lineHasTaxInfo = true;
						invoiceHasTaxInfo = true;
					}
				}
				reqItem.setNettingFlag(NETTING_FLAG_NO);
				if (!CommonUtil.isEmpty(in.getTaxRate())) {
					BigDecimal taxRate = str2BigDecimal(in.getTaxRate());
					if (taxRate == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Tax Rate invalid";
					else {
						reqItem.setTaxRate(taxRate);
						lineHasTaxInfo = true;
						invoiceHasTaxInfo = true;
					}
				}
				if (!CommonUtil.isEmpty(in.getCalculatedTaxAmount())) {
					BigDecimal calculatedTaxAmount = str2BigDecimal(in.getCalculatedTaxAmount());
					if (calculatedTaxAmount == null)
						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Calculated Tax Amount invalid";
					else {
						reqItem.setCalculatedTaxAmount(calculatedTaxAmount);
						if (calculatedTaxAmount.compareTo(new BigDecimal(0)) != 0) {
							lineHasTaxInfo = true;
							invoiceHasTaxInfo = true;
						}
					}
				}
				if (lineHasTaxInfo) {
					List<InsightRefVATCode> list = taxesCodeMap2.get(signedCo);
					if (list == null) {
//						errorMsg = errorMsg + (errorMsg.length() > 0 ? "," : "") + "Invalid tax code/tax rate/tax amount";
						if (reqItem.getCalculatedTaxAmount() != null)
							totalCalculatedTaxAmount = totalCalculatedTaxAmount.add(reqItem.getCalculatedTaxAmount());
						reqItem.setTaxCode(null);
						reqItem.setTaxRate(null);
						reqItem.setCalculatedTaxAmount(null);
					}
				}
				logger.debug("========== (detail) errorMsg: " + errorMsg + " ==========");
				req.getLineItems().add(reqItem);
				if (errorMsg.length() > 0) {
					isMapper.logTblISInvoiceUpload(PROCESS_STATE_VALIDATE_FAILURE, (errorMsg.length() > 500 ? errorMsg.substring(0, 500) : errorMsg), null, in.getId());
					hasError = true;
				}
			}
			if (invoiceHasTaxInfo)
				handleTaxInfo(req, (req.getTotalTaxAmount() != null && totalCalculatedTaxAmount.compareTo(new BigDecimal(0)) == 0) ? req.getTotalTaxAmount() : totalCalculatedTaxAmount);
			outList.add(req);
			logger.debug("========== outList.size: " + outList.size() + " ==========");
		}
		if (hasError)
			return null;
		else
			return outList;
	}

	private void handleTaxInfo(GenerateIsRequest req, BigDecimal totalCalculatedTaxAmount) {
		BigDecimal invoiceTaxAmount = new BigDecimal(0);
		if (req != null) {
			List<InsightRefVATCode> list = taxesCodeMap2.get(req.getChargeToCompany());
		  if (list == null) {
			GenerateIsRequestItem taxItem = new GenerateIsRequestItem();
			taxItem.setItemDescription("Tax");
			taxItem.setDisputeAmount(new BigDecimal(0));
			taxItem.setTransactionCost(1);
			taxItem.setNettingFlag(NETTING_FLAG_NO);
			if (req.getLineItems() != null && req.getLineItems().size() > 0) {
				taxItem.setPeriodFrom(req.getLineItems().get(0).getPeriodFrom());
				taxItem.setPeriodTo(req.getLineItems().get(req.getLineItems().size() - 1).getPeriodTo());
				taxItem.setQuantity(req.getLineItems().get(0).getQuantity());
			}
			taxItem.setChargedAmount(totalCalculatedTaxAmount);
			req.getLineItems().add(taxItem);
		  }
		  else {
			GenerateIsRequestItem taxItem = new GenerateIsRequestItem();
			taxItem.setItemDescription("Tax");
			taxItem.setDisputeAmount(new BigDecimal(0));
			taxItem.setTransactionCost(1);
			taxItem.setNettingFlag(NETTING_FLAG_NO);
			for (GenerateIsRequestItem reqItem : req.getLineItems()) {
				taxItem.setPeriodFrom(reqItem.getPeriodFrom());
				taxItem.setPeriodTo(reqItem.getPeriodTo());
				taxItem.setQuantity(reqItem.getQuantity());
				// only tax rate
				if (reqItem.getTaxCode() == null && (reqItem.getCalculatedTaxAmount() == null || reqItem.getCalculatedTaxAmount().compareTo(new BigDecimal (0)) == 0)) {
					for (InsightRefVATCode code : list) {
						if (code.getRate().compareTo(reqItem.getTaxRate()) == 0) {
							reqItem.setTaxCode(code.getTaxCode());
							reqItem.setCalculatedTaxAmount(reqItem.getChargedAmount().multiply(reqItem.getTaxRate().multiply(new BigDecimal ("0.01"))));
							taxItem.setTaxCode(code.getTaxCode());
							invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
							break;
						}
					}
				}
				// only tax amount
				else if (reqItem.getTaxCode() == null && (reqItem.getTaxRate() == null || reqItem.getTaxRate().compareTo(new BigDecimal (0)) == 0)) {
					BigDecimal rate = reqItem.getCalculatedTaxAmount().multiply(new BigDecimal(100)).divide(reqItem.getChargedAmount(), 4, BigDecimal.ROUND_HALF_UP);
					logger.debug("========== rate: " + rate + " ==========");
					for (InsightRefVATCode code : list) {
						if (code.getRate().compareTo(rate) == 0) {
							reqItem.setTaxCode(code.getTaxCode());
							reqItem.setTaxRate(code.getRate());
							taxItem.setTaxCode(code.getTaxCode());
							invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
							break;
						}
					}
				}
				// only tax code
				else if ((reqItem.getTaxRate() == null || reqItem.getTaxRate().compareTo(new BigDecimal (0)) == 0) && (reqItem.getCalculatedTaxAmount() == null || reqItem.getCalculatedTaxAmount().compareTo(new BigDecimal (0)) == 0)) {
					InsightRefVATCode code = taxesCodeMap1.get(req.getChargeToCompany() + "," + reqItem.getTaxCode());
					if (code != null) {
						reqItem.setTaxRate(code.getRate());
						reqItem.setCalculatedTaxAmount(reqItem.getChargedAmount().multiply(code.getRate().multiply(new BigDecimal ("0.01"))));
						taxItem.setTaxCode(reqItem.getTaxCode());
						invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
					}
				}
				// only without tax rate
				else if (reqItem.getTaxRate() == null || reqItem.getTaxRate().compareTo(new BigDecimal (0)) == 0) {
					InsightRefVATCode code = taxesCodeMap1.get(req.getChargeToCompany() + "," + reqItem.getTaxCode());
					if (code != null)
						reqItem.setTaxRate(code.getRate());
					taxItem.setTaxCode(reqItem.getTaxCode());
					invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
				}
				// only without tax amount
				else if (reqItem.getCalculatedTaxAmount() == null || reqItem.getCalculatedTaxAmount().compareTo(new BigDecimal (0)) == 0) {
					InsightRefVATCode code = taxesCodeMap1.get(req.getChargeToCompany() + "," + reqItem.getTaxCode());
					if (code != null) {
						reqItem.setCalculatedTaxAmount(reqItem.getChargedAmount().multiply(code.getRate().multiply(new BigDecimal ("0.01"))));
						invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
					}
					taxItem.setTaxCode(reqItem.getTaxCode());
				}
				// only without tax code
				else if (reqItem.getTaxCode() == null) {
					for (InsightRefVATCode code : list) {
						if (code.getRate().compareTo(reqItem.getTaxRate()) == 0) {
							reqItem.setTaxCode(code.getTaxCode());
							taxItem.setTaxCode(code.getTaxCode());
							break;
						}
					}
					invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
				}
				// with tax code, tax rate, tax amount
				else {
					taxItem.setTaxCode(reqItem.getTaxCode());
					invoiceTaxAmount = invoiceTaxAmount.add(reqItem.getCalculatedTaxAmount());
				}
			}
			taxItem.setChargedAmount(invoiceTaxAmount);
			req.getLineItems().add(taxItem);
		  }
		}
	}

	private Date str2Date(String dateString, String format) {
		try {
			if (dateString == null)
				return null;
			SimpleDateFormat formatter = new SimpleDateFormat(format);
			formatter.setLenient(false);
			return formatter.parse(dateString);
		}
		catch (ParseException e) {
			return null;
		}
	}

	public BigDecimal str2BigDecimal(String str) {
		try {
			if (str == null)
				return null;
			return new BigDecimal(str);
		}
		catch (NumberFormatException e) {
			return null;
		}
	}

	public Integer str2Integer(String str) {
		try {
			if (str == null)
				return null;
			return Integer.parseInt(str);
		}
		catch (NumberFormatException e) {
			return null;
		}
	}

}
