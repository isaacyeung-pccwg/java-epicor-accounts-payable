package com.pccwglobal.epicor.proxy.jdbc.mapper;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.pccwglobal.epicor.proxy.vo.insight.InsightCoEntities;
import com.pccwglobal.epicor.proxy.vo.insight.InsightEpicorPayMethod;
import com.pccwglobal.epicor.proxy.vo.insight.InsightGenericCode;
import com.pccwglobal.epicor.proxy.vo.insight.InsightInterCoInvcCreditRpt;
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
import com.pccwglobal.epicor.proxy.vo.insight.InsightIsVoucher;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcActFlow;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcCostItem;
import com.pccwglobal.epicor.proxy.vo.insight.InsightPcEventLog;
import com.pccwglobal.epicor.proxy.vo.insight.InsightRefVATCode;

@Mapper
public interface InvoiceSettlementMapper {

	@Results({
			@Result(property = "isid", column = "ISID"),
			@Result(property = "identifier", column = "IDENTIFIER"),
	})
	@Select("SELECT DISTINCT ISID, IDENTIFIER FROM tblIS_apinpchg WHERE PROCESSED IS NULL ORDER BY ID DESC")
	List<InsightIsApinpchg> getUnprocessed();

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "isid", column = "ISID"),
			@Result(property = "identifier", column = "IDENTIFIER"),
	})
	@Select("SELECT ID FROM tblIS_apinpchg WHERE ISID = #{isid} AND IDENTIFIER = #{identifier} AND PROCESSED IS NOT NULL ORDER BY ID DESC")
	List<InsightIsApinpchg> checkProcessed(Integer isid, String identifier);

	@Update("UPDATE tblIS_apinpchg SET HandshakeDate = NOW(), PROCESSED = #{msg}, LastUpdDate = NOW() WHERE ID = #{id}")
	void logStartHandshake(String msg, Integer id);

	@Update("UPDATE tblIS_apinpchg SET PROCESSED = #{msg}, LastUpdDate = NOW() WHERE ID = #{id}")
	void logApinpchg(String msg, Integer id);

	@Update("UPDATE tblIS_apinpcdt SET PROCESSED = #{msg}, LastUpdDate = NOW() WHERE ID = #{id}")
	void logApinpcdt(String msg, Integer id);

	@Update("UPDATE tblIS_apinpchg SET LEGAL_NUMBER = #{legalNumber}, PROCESSED = #{msg}, LastUpdDate = NOW() WHERE ID = #{id}")
	void updateLegalNumber(String legalNumber, String msg, Integer id);

	@Update("UPDATE tblISVoucher set VoucherNum = #{legalNumber} WHERE ID = ${voucherId}")
	void updateVoucherNum(String legalNumber, Integer voucherId);

	@Update("UPDATE tblISVoucher set DMNum = #{legalNumber} WHERE ID = ${voucherId}")
	void updateDebitMemoNum(String legalNumber, Integer voucherId);

	@Update("INSERT INTO tblPCEventLog (LevelInd, ReferenceID, LogDate, LogUser, DocType, Action, Description) VALUES ('ISInv', #{isid}, now(), 'insight', 'HANDSHAKE', 'Handshake', #{description})")
	void logEvent(String isid, String description);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "isid", column = "ISID"),
			@Result(property = "identifier", column = "IDENTIFIER"),
			@Result(property = "handshakeDate", column = "HandshakeDate"),
			@Result(property = "processed", column = "PROCESSED"),
			@Result(property = "voucherId", column = "VOUCHER_ID"),
			@Result(property = "invoiceComment", column = "InvoiceComment"),
			@Result(property = "trxCtrlNum", column = "trx_ctrl_num"),
			@Result(property = "trxType", column = "trx_type"),
			@Result(property = "docCtrlNum", column = "doc_ctrl_num"),
			@Result(property = "applyToNum", column = "apply_to_num"),
			@Result(property = "userTrxTypeCode", column = "user_trx_type_code"),
			@Result(property = "batchCode", column = "batch_code"),
			@Result(property = "poCtrlNum", column = "po_ctrl_num"),
			@Result(property = "vendOrderNum", column = "vend_order_num"),
			@Result(property = "ticketNum", column = "ticket_num"),
			@Result(property = "dateApplied", column = "date_applied"),
			@Result(property = "dateAging", column = "date_aging"),
			@Result(property = "dateDue", column = "date_due"),
			@Result(property = "dateDoc", column = "date_doc"),
			@Result(property = "dateEntered", column = "date_entered"),
			@Result(property = "dateReceived", column = "date_received"),
			@Result(property = "dateRequired", column = "date_required"),
			@Result(property = "dateRecurring", column = "date_recurring"),
			@Result(property = "dateDiscount", column = "date_discount"),
			@Result(property = "postingCode", column = "posting_code"),
			@Result(property = "vendorCode", column = "vendor_code"),
			@Result(property = "payToCode", column = "pay_to_code"),
			@Result(property = "branchCode", column = "branch_code"),
			@Result(property = "classCode", column = "class_code"),
			@Result(property = "approvalCode", column = "approval_code"),
			@Result(property = "commenCode", column = "comment_code"),
			@Result(property = "fobCode", column = "fob_code"),
			@Result(property = "termsCode", column = "terms_code"),
			@Result(property = "taxCode", column = "tax_code"),
			@Result(property = "recurringCode", column = "recurring_code"),
			@Result(property = "locationCode", column = "location_code"),
			@Result(property = "paymentCode", column = "payment_code"),
			@Result(property = "postedFlag", column = "posted_flag"),
			@Result(property = "amtGross", column = "amt_gross"),
			@Result(property = "amtDiscount", column = "amt_discount"),
			@Result(property = "amtTax", column = "amt_tax"),
			@Result(property = "amtFreight", column = "amt_freight"),
			@Result(property = "amtMisc", column = "amt_misc"),
			@Result(property = "amtNet", column = "amt_net"),
			@Result(property = "amtPaid", column = "amt_paid"),
			@Result(property = "amtDue", column = "amt_due"),
			@Result(property = "amtRestock", column = "amt_restock"),
			@Result(property = "amtTaxIncluded", column = "amt_tax_included"),
			@Result(property = "frtCalcTax", column = "frt_calc_tax"),
			@Result(property = "docDesc", column = "doc_desc"),
			@Result(property = "companyCode", column = "company_code"),
			@Result(property = "natCurCode", column = "nat_cur_code"),
			@Result(property = "rateTypeHome", column = "rate_type_home"),
			@Result(property = "rateTypeOper", column = "rate_type_oper"),
			@Result(property = "rateHome", column = "rate_home"),
			@Result(property = "rateOper", column = "rate_oper"),
			@Result(property = "netOriginalAmt", column = "net_original_amt"),
			@Result(property = "orgId", column = "org_id"),
	})
	@Select("SELECT * FROM tblIS_apinpchg WHERE ISID = #{isid} AND PROCESSED IS NULL ORDER BY ID DESC")
	List<InsightIsApinpchg> getIsApinpchg(String isid);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "isid", column = "ISID"),
			@Result(property = "identifier", column = "IDENTIFIER"),
			@Result(property = "processed", column = "PROCESSED"),
			@Result(property = "wONum", column = "WONum"),
			@Result(property = "lineComment", column = "LineComment"),
			@Result(property = "trxCtrlNum", column = "trx_ctrl_num"),
			@Result(property = "trxType", column = "trx_type"),
			@Result(property = "sequenceId", column = "sequence_id"),
			@Result(property = "locationCode", column = "location_code"),
			@Result(property = "itemCode", column = "item_code"),
			@Result(property = "qtyOrdered", column = "qty_ordered"),
			@Result(property = "qtyReceived", column = "qty_received"),
			@Result(property = "taxCode", column = "tax_code"),
			@Result(property = "poCtrlNum", column = "po_ctrl_num"),
			@Result(property = "unitCode", column = "unit_code"),
			@Result(property = "unitPrice", column = "unit_price"),
			@Result(property = "amtDiscount", column = "amt_discount"),
			@Result(property = "amtFreight", column = "amt_freight"),
			@Result(property = "amtTax", column = "amt_tax"),
			@Result(property = "amtMisc", column = "amt_misc"),
			@Result(property = "amtExtended", column = "amt_extended"),
			@Result(property = "calcTax", column = "calc_tax"),
			@Result(property = "dateEntered", column = "date_entered"),
			@Result(property = "glExpAcct", column = "gl_exp_acct"),
			@Result(property = "lineDesc", column = "line_desc"),
			@Result(property = "serialId", column = "serial_id"),
			@Result(property = "companyId", column = "company_id"),
			@Result(property = "poOrigFlag", column = "po_orig_flag"),
			@Result(property = "recCompanyCode", column = "rec_company_code"),
			@Result(property = "orgId", column = "org_id"),
	})
	@Select("SELECT * FROM tblIS_apinpcdt WHERE IDENTIFIER = #{identifier} ORDER BY sequence_id")
	List<InsightIsApinpcdt> getIsApinpcdt(String identifier);

	@Select("SELECT COUNT(*) FROM tblStaffGps WHERE GroupID = 'ISC' AND Region = 'VOICE' AND LoginName IN (SELECT ActionUser FROM tblPCActFlow WHERE LevelInd = 'IS' AND ReferenceID = #{isid} AND Sequence = 1 AND Role = 'Creator')")
	int isVoiceIS(String isid);

	@Select("SELECT CodeValue FROM tblGenericCode WHERE CodeType = 'ISBatSize'")
	String getIsBatchSize();

//	@Select("SELECT Description FROM tblGenericCode WHERE CodeType = 'SysDefault' AND CodeCat = 'COAdefault'")
//	String getDefaultCoa();

	@Select("SELECT Description FROM tblGenericCode WHERE CodeType = 'ISCheck' AND CodeCat = 'ISHandShake' AND CodeValue = 'NonBalanceSheetGLCode'")
	String getDefaultStarting();

	@Select("SELECT Description FROM tblGenericCode WHERE CodeType = #{codeType} AND CodeCat = #{codeCat}")
	String getGenericCodeDescription(String codeType, String codeCat);

	@Select("SELECT CodeValue FROM tblGenericCode WHERE CodeType = #{codeType} AND CodeCat = #{codeCat} AND FilterCode = #{filterCode}")
	String getGenericCodeValue(String codeType, String codeCat, String filterCode);

	@Update("<script>"
			+ "<if test='i.isInsert == true'>INSERT INTO</if>"
			+ "<if test='i.isInsert == false'>UPDATE</if>"
			+ " tblISInvoice SET SignedCo = #{i.signedCo}"
			+ ", ChargeCompName = #{i.chargeCompName}"
			+ ", VendorCode = #{i.vendorCode}"
			+ ", InvoiceNum = #{i.invoiceNum}"
			+ ", NormalizedInvoiceNum = #{i.normalizedInvoiceNum}"
			+ ", ReceiveDate = #{i.receiveDate}"
			+ ", InvoiceDate = #{i.invoiceDate}"
			+ ", DueDate = #{i.dueDate}"
			+ ", Currency = #{i.currency}"
			+ ", InvoiceAmount = #{i.invoiceAmount}"
			+ ", InvoiceStatus = #{i.invoiceStatus}"
			+ ", InvCurrentStep = #{i.invCurrentStep}"
			+ ", NextPaymentSeq = #{i.nextPaymentSeq}"
			+ ", PaymentCode = #{i.paymentCode}"
			+ ", NettingFlag = #{i.nettingFlag}"
			+ ", PaymentTerm = #{i.paymentTerm}"
			+ ", PaytoCode= #{i.paytoCode}"
			+ "<if test='i.isInsert == true'>"
			+ ", CreateUser = #{i.createUser}"
			+ ", CreateDate = NOW()"
			+ "</if>"
			+ ", LastUpdUser = #{i.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ "<if test='i.isInsert == false'>WHERE ID = #{i.id}</if>"
			+ "</script>"
	)
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void updateTblISInvoice (@Param("i") InsightIsInvoice invoice); 

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "levelInd", column = "LEVEL_IND"),
			@Result(property = "referenceID", column = "REFERENCE_ID"),
			@Result(property = "sequence", column = "SEQUENCE"),
			@Result(property = "role", column = "ROLE"),
			@Result(property = "actionUser", column = "ACTION_USER"),
			@Result(property = "statusName", column = "STATUS_NAME"),
			@Result(property = "amount1", column = "AMOUNT1"),
			@Result(property = "amount2", column = "AMOUNT2"),
			@Result(property = "filter1", column = "FILTER1"),
	})
	@Select("SELECT NULL AS ID, NULL AS LEVEL_IND, NULL AS REFERENCE_ID, s.Sequence AS SEQUENCE, IFNULL(r.Description,'') AS ROLE, '' AS ACTION_USER, s.Description AS STATUS_NAME, NULL AS AMOUNT1, NULL AS AMOUNT2, NULL AS FILTER1"
			+ " FROM tblGenericCode AS s LEFT JOIN tblGenericCode AS r ON s.Sequence = r.Sequence AND r.CodeType = 'ISStatus' AND r.CodeCat = 'Role'"
			+ " WHERE s.CodeType = 'ISStatus' AND (s.CodeCat='Status' OR s.CodeCat='CNStatus') GROUP BY s.Sequence ORDER BY s.Sequence ASC"
			)
	List<InsightPcActFlow> getInsightPcActFlow();

	@Insert("INSERT INTO tblPCActFlow SET LevelInd = #{af.levelInd}"
			+ ", ReferenceID = #{af.referenceID}"
			+ ", Sequence = #{af.sequence}"
			+ ", Role = #{af.role}"
			+ ", StatusName = #{af.statusName}"
			+ ", ActionUser = #{af.actionUser}"
			)
	void insertTblPCActFlow (@Param("af") InsightPcActFlow actFlow); 

	@Insert("INSERT INTO tblPCEventLog SET LevelInd = #{el.levelInd}"
			+ ", ReferenceID = #{el.referenceID}"
			+ ", LogDate = NOW()"
			+ ", LogUser = #{el.logUser}"
			+ ", DocType = #{el.docType}"
			+ ", Action = #{el.action}"
			+ ", Description = #{el.description}"
			)
	void insertTblPCEventLog(@Param("el") InsightPcEventLog eventLog);

	@Update("<script>"
			+ "<if test='il.isInsert == true'>INSERT INTO</if>"
			+ "<if test='il.isInsert == false'>UPDATE</if>"
			+ " tblISInvLine SET InvoiceID = #{il.invoiceId}"
			+ ", InvoiceLine = #{il.invoiceLine}"
			+ ", Description = #{il.description}"
			+ ", PeriodFrom = #{il.periodFrom}"
			+ ", PeriodTo = #{il.periodTo}"
			+ ", ChargeQty = #{il.chargeQty}"
			+ ", VendorRef = #{il.vendorRef}"
			+ ", PONum = #{il.poNum}"
			+ ", InvAmount = #{il.invAmount}"
			+ ", DisputeAmount = #{il.disputeAmount}"
			+ ", NettingFlag = #{il.nettingFlag}"
			+ ", TaxFlag = #{il.taxFlag}"
			+ ", GLCode = #{il.glCode}"
			+ ", TaxCode = #{il.taxCode}"
			+ ", TaxAmount = #{il.taxAmount}"
			+ ", RecordType = #{il.recordType}"
			+ ", LineStatus = #{il.lineStatus}"
			+ ", PRRequester = #{il.prRequester}"
			+ ", CurrentStep = #{il.currentStep}"
			+ "<if test='il.isInsert == true'>"
			+ ", CreateUser = #{il.createUser}"
			+ ", CreateDate = NOW()"
			+ "</if>"
			+ ", LastUpdUser = #{il.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ "<if test='il.isInsert == false'>WHERE ID = #{il.id}</if>"
			+ "</script>"
			)
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void updateTblISInvLine (@Param("il") InsightIsInvLine invLine); 

	@Select("SELECT COUNT(*) FROM tblISOldInvoice WHERE VendorCode = #{vendorCode} AND InvoiceNum = #{invoiceNum}")
	int checkInvNumInOldInvoice(String vendorCode, String invoiceNum);

	@Select("SELECT CONCAT('IS',LPAD(ID,8,0)) AS ISID FROM tblISInvoice WHERE VendorCode = #{vendorCode} AND InvoiceNum = #{invoiceNum} AND InvCurrentStep <> 0")
	List<String> checkInvNumInInvoice(String vendorCode, String invoiceNum);

	@Select("SELECT CoName FROM tblRegisteredCo WHERE Active=1 AND ID = #{companyId}")
	String getCompanyName(Integer companyId);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "invoiceNum", column = "InvoiceNum"),
			@Result(property = "normalizedInvoiceNum", column = "NormalizedInvoiceNum"),
			@Result(property = "receiveDate", column = "ReceiveDate"),
			@Result(property = "invoiceDate", column = "InvoiceDate"),
			@Result(property = "dueDate", column = "DueDate"),
			@Result(property = "paymentTerm", column = "PaymentTerm"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "invoiceAmount", column = "InvoiceAmount"),
			@Result(property = "invoiceStatus", column = "InvoiceStatus"),
			@Result(property = "invCurrentStep", column = "InvCurrentStep"),
			@Result(property = "nextPaymentSeq", column = "NextPaymentSeq"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "createDate", column = "CreateDate"),
			@Result(property = "lastUpdUser", column = "LastUpdUser"),
			@Result(property = "lastUpdDate", column = "LastUpdDate"),
			@Result(property = "paytoCode", column = "PaytoCode"),
			@Result(property = "paymentCode", column = "PaymentCode"),
			@Result(property = "chargeCompName", column = "ChargeCompName"),
			@Result(property = "nettingFlag", column = "NettingFlag"),
	})
	@Select("SELECT ID, SignedCo, VendorCode, InvoiceNum, NormalizedInvoiceNum, ReceiveDate, InvoiceDate, DueDate, PaymentTerm, Currency, InvoiceAmount, InvoiceStatus, InvCurrentStep, NextPaymentSeq, CreateUser, CreateDate, LastUpdUser, LastUpdDate, PaytoCode, PaymentCode, ChargeCompName, NettingFlag"
			+ " FROM tblISInvoice WHERE ID = #{invoiceId}"
			)
	InsightIsInvoice getInsightIsInvoice(Integer invoiceId);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "invoiceId", column = "InvoiceID"),
			@Result(property = "invoiceLine", column = "InvoiceLine"),
			@Result(property = "description", column = "Description"),
			@Result(property = "periodFrom", column = "PeriodFrom"),
			@Result(property = "periodTo", column = "PeriodTo"),
			@Result(property = "chargeQty", column = "ChargeQty"),
			@Result(property = "vendorRef", column = "VendorRef"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "invAmount", column = "InvAmount"),
			@Result(property = "disputeAmount", column = "DisputeAmount"),
			@Result(property = "lineStatus", column = "LineStatus"),
			@Result(property = "currentStep", column = "CurrentStep"),
			@Result(property = "prRequester", column = "PRRequester"),
			@Result(property = "prLineId", column = "PRLineID"),
			@Result(property = "nettingFlag", column = "NettingFlag"),
			@Result(property = "taxFlag", column = "TaxFlag"),
			@Result(property = "recordType", column = "RecordType"),
			@Result(property = "glCode", column = "GLCode"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "createDate", column = "CreateDate"),
			@Result(property = "lastUpdUser", column = "LastUpdUser"),
			@Result(property = "lastUpdDate", column = "LastUpdDate"),
			@Result(property = "taxCode", column = "TaxCode"),
			@Result(property = "taxAmount", column = "TaxAmount"),
	})
	@Select("SELECT ID, InvoiceID, InvoiceLine, Description, PeriodFrom, PeriodTo, ChargeQty, VendorRef, PONum, InvAmount, DisputeAmount, LineStatus, CurrentStep, PRRequester, PRLineID, NettingFlag, TaxFlag, RecordType, GLCode, CreateUser, CreateDate, LastUpdUser, LastUpdDate, TaxCode, TaxAmount"
			+ " FROM tblISInvLine WHERE InvoiceID = #{invoiceId}"
			)
	List<InsightIsInvLine> getInsightIsInvLine(Integer invoiceId);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "invLineId", column = "InvLineID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "quantity", column = "Quantity"),
			@Result(property = "amount", column = "Amount"),
			@Result(property = "glCode", column = "GLCode"),
			@Result(property = "voucherId", column = "VoucherID"),
			@Result(property = "voucherLine", column = "VoucherLine"),
			@Result(property = "originalInvoiceId", column = "OriginalInvoiceID"),
			@Result(property = "originalInvLineId", column = "OriginalInvLineID"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "createDate", column = "CreateDate"),
			@Result(property = "lastUpdUser", column = "LastUpdUser"),
			@Result(property = "lastUpdDate", column = "LastUpdDate"),
	})
	@Select("SELECT ID, InvLineID, CostItemID, Quantity, Amount, GLCode, VoucherID, VoucherLine, OriginalInvoiceID, OriginalInvLineID, CreateUser, CreateDate, LastUpdUser, LastUpdDate"
			+ " FROM tblISMatchCI WHERE InvLineID = #{invLineId}"
			)
	List<InsightIsMatchCI> getInsightIsMatchCI(Integer invLineId);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "srNum", column = "SRNum"),
			@Result(property = "costType", column = "CostType"),
			@Result(property = "costCat", column = "CostCat"),
			@Result(property = "costSubCat", column = "CostSubCat"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "itemCode", column = "ItemCode"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "glCode", column = "GLCode"),
			@Result(property = "ccc", column = "CCC"),
			@Result(property = "wONum", column = "WONum"),
			@Result(property = "vendorDocNum", column = "VendorDocNum"),
			@Result(property = "vendorCircuitID", column = "VendorCircuitID"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "pccwgServiceID", column = "PCCWGServiceID"),
			@Result(property = "budgetType", column = "BudgetType"),
			@Result(property = "shipToLoc", column = "ShipToLoc"),
	})
	@Select("SELECT C.ID, C.SignedCo, C.VendorCode, C.SRNum, C.CostType, C.CostCat, C.CostSubCat, C.PONum, C.ItemCode, C.Currency, C.UnitCost, C.GLCode, C.CCC, C.WONum, C.VendorDocNum, C.VendorCircuitID, C.ItemStatus, C.PCCWGServiceID, C.BudgetType, H.ShipToLoc FROM tblPCReceipts R, tblPCCostItem C LEFT OUTER JOIN tblPCReqDetail D ON C.ReqDetailID = D.ID LEFT OUTER JOIN tblPCReqHeader H ON D.ReqID = H.ID WHERE R.CostItemID = C.ID AND R.ID = #{receiptId}")
	InsightPcCostItem getInsightPcCostItem(Integer receiptId);

	@Update("<script>"
			+ "<if test='m.isInsert == true'>INSERT INTO</if>" 
			+ "<if test='m.isInsert == false'>UPDATE</if>"
			+ " tblISMatchCI SET InvLineID = #{m.invLineId}"
			+ ", CostItemId = #{m.costItemId}"
			+ ", Quantity = #{m.quantity}"
			+ ", Amount = #{m.amount}"
			+ ", GLCode = #{m.glCode}"
			+ ", VoucherId = #{m.voucherId}"
			+ ", VoucherLine = #{m.voucherLine}"
			+ ", OriginalInvoiceId = #{m.originalInvoiceId}"
			+ ", OriginalInvLineId = #{m.originalInvLineId}"
			+ "<if test='m.isInsert == true'>"
			+ ", CreateUser = #{m.createUser}"
			+ ", CreateDate = NOW()"
			+ "</if>"
			+ ", LastUpdUser = #{m.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ "<if test='m.isInsert == false'>WHERE ID = #{m.id}</if>"
			+ "</script>"
			)
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void updateTblISMatchCI(@Param("m") InsightIsMatchCI matchCI);

	@Update("UPDATE tblISMatchCI SET Amount = Amount + #{diff} WHERE ID = #{id}")
	void updateTblISMatchCIAmount(Integer id, BigDecimal diff);

	@Insert("INSERT INTO tblISMatchReceipt SET CIMatchID = #{mr.ciMatchId}"
			+ ", ReceiptId = #{mr.receiptId}"
			+ ", MatchQty = #{mr.matchQty}"
			+ ", CreateUser = #{mr.createUser}"
			+ ", CreateDate = NOW()"
			+ ", LastUpdUser = #{mr.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			)
	void insertTblISMatchReceipt(@Param("mr") InsightIsMatchReceipt matchReceipt);

	@Select("SELECT EpicorCode FROM tblVendor WHERE PaymentGroup IN (SELECT PaymentGroup FROM tblVendor WHERE GroupPayer = 1 AND EpicorCode = #{vendorCode})")
	List<String> getSamePaymentGroupVendorList(String vendorCode);

	@Select("SELECT IFNULL(R.ReceiveQty,0) - IFNULL(SUM(MR.MatchQty),0) FROM tblPCReceipts R LEFT OUTER JOIN tblISMatchReceipt MR ON R.ID = MR.ReceiptID WHERE R.ID = #{receiptId} AND R.ConfirmFlag = 1 GROUP BY MR.ReceiptID")
	BigDecimal getRemainingQuantity(Integer receiptId);

	@Select("SELECT Description FROM tblGenericCode WHERE CodeType = 'SysDefault' AND CodeCat = 'VOE11GLCode' AND CodeValue = '0' LIMIT 1")
	String getDefaultGLCode();

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "taxCode", column = "TaxCode"),
		@Result(property = "englishName", column = "EnglishName"),
		@Result(property = "rate", column = "Rate"),
		@Result(property = "reverseRate", column = "ReverseRate"),
		@Result(property = "nonDeductRate", column = "NonDeductRate"),
		@Result(property = "taxAccount", column = "TaxAccount"),
		@Result(property = "reverseTaxAccount", column = "ReverseTaxAccount"),
		@Result(property = "nonDeductAccount", column = "NonDeductAccount"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "aliasTaxCode", column = "AliasTaxCode"),
	})
//	@Select("<script>SELECT ID, TaxCode, EnglishName, Rate, ReverseRate, NonDeductRate, TaxAccount, ReverseTaxAccount, NonDeductAccount, SignedCo, AliasTaxCode FROM tblRefVATCode WHERE Category IN ('AP','ALL') AND EffectiveFrom <= NOW() AND EffectiveFrom <= DATE_FORMAT(NOW(), '%Y-%m-%d') AND EffectiveTo >= DATE_FORMAT(NOW(), '%Y-%m-%d')<if test='signedCo != null'> AND SignedCo = #{signedCo}</if></script>")
//	@Select("SELECT ID, TaxCode, EnglishName, Rate, ReverseRate, NonDeductRate, TaxAccount, ReverseTaxAccount, NonDeductAccount, SignedCo, AliasTaxCode FROM tblRefVATCode WHERE Category IN ('AP','ALL') AND EffectiveFrom <= NOW() AND EffectiveFrom <= DATE_FORMAT(NOW(), '%Y-%m-%d') AND EffectiveTo >= DATE_FORMAT(NOW(), '%Y-%m-%d') AND SignedCo = #{signedCo}")
	@Select("<script>SELECT ID, TaxCode, EnglishName, Rate, ReverseRate, NonDeductRate, TaxAccount, ReverseTaxAccount, NonDeductAccount, SignedCo, AliasTaxCode FROM tblRefVATCode WHERE Category IN ('AP','ALL') AND EffectiveFrom &lt;= NOW() AND EffectiveFrom &lt;= DATE_FORMAT(NOW(), '%Y-%m-%d') AND EffectiveTo &gt;= DATE_FORMAT(NOW(), '%Y-%m-%d')<if test='signedCo != null'> AND SignedCo = #{signedCo}</if></script>")
	List<InsightRefVATCode> getTaxCodeList(Integer signedCo);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "taxCode", column = "TaxCode"),
		@Result(property = "englishName", column = "EnglishName"),
		@Result(property = "rate", column = "Rate"),
		@Result(property = "reverseRate", column = "ReverseRate"),
		@Result(property = "nonDeductRate", column = "NonDeductRate"),
		@Result(property = "taxAccount", column = "TaxAccount"),
		@Result(property = "reverseTaxAccount", column = "ReverseTaxAccount"),
		@Result(property = "nonDeductAccount", column = "NonDeductAccount"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "aliasTaxCode", column = "AliasTaxCode"),
	})
	@Select("SELECT ID, TaxCode, EnglishName, Rate, ReverseRate, NonDeductRate, TaxAccount, ReverseTaxAccount, NonDeductAccount, SignedCo, AliasTaxCode FROM tblRefVATCode WHERE Category IN ('AP','ALL') AND EffectiveFrom <= NOW() AND EffectiveFrom <= DATE_FORMAT(NOW(), '%Y-%m-%d') AND EffectiveTo >= DATE_FORMAT(NOW(), '%Y-%m-%d') AND SignedCo = #{signedCo} AND TaxCode = #{taxCode} LIMIT 1")
	InsightRefVATCode getTaxCode(Integer signedCo, String taxCode);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "taxCode", column = "TaxCode"),
		@Result(property = "englishName", column = "EnglishName"),
		@Result(property = "rate", column = "Rate"),
		@Result(property = "reverseRate", column = "ReverseRate"),
		@Result(property = "nonDeductRate", column = "NonDeductRate"),
		@Result(property = "taxAccount", column = "TaxAccount"),
		@Result(property = "reverseTaxAccount", column = "ReverseTaxAccount"),
		@Result(property = "nonDeductAccount", column = "NonDeductAccount"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "aliasTaxCode", column = "AliasTaxCode"),
	})
	@Select("SELECT ID, TaxCode, EnglishName, Rate, ReverseRate, NonDeductRate, TaxAccount, ReverseTaxAccount, NonDeductAccount, SignedCo, AliasTaxCode FROM tblRefVATCode WHERE Category IN ('AP','ALL') AND EffectiveFrom <= NOW() AND EffectiveFrom <= DATE_FORMAT(NOW(), '%Y-%m-%d') AND EffectiveTo >= DATE_FORMAT(NOW(), '%Y-%m-%d') AND SignedCo = #{signedCo} AND TaxCode LIKE #{taxCode}")
	List<InsightRefVATCode> searchTaxCode(Integer signedCo, String taxCode);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "taxCode", column = "TaxCode"),
		@Result(property = "taxRate", column = "TaxRate"),
		@Result(property = "defaultFlag", column = "DefaultFlag"),
	})
	@Select("SELECT ID, SignedCo, TaxCode, TaxRate, DefaultFlag FROM tblInterCoServOrderTaxConfig WHERE SignedCo = #{signedCo}")
	List<InsightInterCoServOrderTaxConfig> findTaxCodeConfig(Integer signedCo);

	@Insert("INSERT INTO tblIS_apinpcdt SET ISID = #{t.isid}"
			+ ", IDENTIFIER = #{t.identifier}"
			+ ", LastUpdUser = #{t.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ ", PROCESSED = #{t.processed}"
			+ ", WONum = #{t.wONum}"
			+ ", LineComment = #{t.lineComment}"
			+ ", MatchCostItemID = #{t.matchCostItemID}"
			+ ", CapexFlag = #{t.capexFlag}"
			+ ", trx_ctrl_num = #{t.trxCtrlNum}"
			+ ", trx_type = #{t.trxType}"
			+ ", sequence_id = #{t.sequenceId}"
			+ ", location_code = #{t.locationCode}"
			+ ", item_code = #{t.itemCode}"
			+ ", bulk_flag = #{t.bulkFlag}"
			+ ", qty_ordered = #{t.qtyOrdered}"
			+ ", qty_received = #{t.qtyReceived}"
			+ ", qty_returned = #{t.qtyReturned}"
			+ ", qty_prev_returned = #{t.qtyPrevReturned}"
			+ ", approval_code = #{t.approvalCode}"
			+ ", tax_code = #{t.taxCode}"
			+ ", return_code = #{t.returnCode}"
			+ ", code_1099 = #{t.code1099}"
			+ ", po_ctrl_num = #{t.poCtrlNum}"
			+ ", unit_code = #{t.unitCode}"
			+ ", unit_price = #{t.unitPrice}"
			+ ", amt_discount = #{t.amtDiscount}"
			+ ", amt_freight = #{t.amtFreight}"
			+ ", amt_tax = #{t.amtTax}"
			+ ", amt_misc = #{t.amtMisc}"
			+ ", amt_extended = #{t.amtExtended}"
			+ ", calc_tax = #{t.calcTax}"
			+ ", date_entered = #{t.dateEntered}"
			+ ", gl_exp_acct = #{t.glExpAcct}"
			+ ", new_gl_exp_acct = #{t.newGlExpAcct}"
			+ ", rma_num = #{t.rmaNum}"
			+ ", line_desc = #{t.lineDesc}"
			+ ", serial_id = #{t.serialId}"
			+ ", company_id = #{t.companyId}"
			+ ", po_orig_flag = #{t.poOrigFlag}"
			+ ", rec_company_code = #{t.recCompanyCode}"
			+ ", new_rec_company_code = #{t.newRecCompanyCode}"
			+ ", reference_code = #{t.referenceCode}"
			+ ", new_reference_code = #{t.newReferenceCode}"
			+ ", org_id = #{t.orgId}"
			+ ", amt_nonrecoverable_tax = #{t.amtNonrecoverableTax}"
			+ ", amt_tax_det = #{t.amtTaxDet}"
			)
	void insertTblISApinpcdt(@Param("t") InsightIsApinpcdt apinpcdt);

	@Insert("INSERT INTO tblIS_apinpchg SET ISID = #{g.isid}"
			+ ", IDENTIFIER = #{g.identifier}"
			+ ", HandshakeDate = #{g.handshakeDate}"
			+ ", LastUpdUser = #{g.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ ", PROCESSED = #{g.processed}"
			+ ", VOUCHER_ID = #{g.voucherId}"
			+ ", InvoiceComment = #{g.invoiceComment}"
			+ ", trx_ctrl_num = #{g.trxCtrlNum}"
			+ ", trx_type = #{g.trxType}"
			+ ", doc_ctrl_num = #{g.docCtrlNum}"
			+ ", apply_to_num = #{g.applyToNum}"
			+ ", user_trx_type_code = #{g.userTrxTypeCode}"
			+ ", batch_code = #{g.batchCode}"
			+ ", po_ctrl_num = #{g.poCtrlNum}"
			+ ", vend_order_num = #{g.vendOrderNum}"
			+ ", ticket_num = #{g.ticketNum}"
			+ ", date_applied = #{g.dateApplied}"
			+ ", date_aging = #{g.dateAging}"
			+ ", date_due = #{g.dateDue}"
			+ ", date_doc = #{g.dateDoc}"
			+ ", date_entered = #{g.dateEntered}"
			+ ", date_received = #{g.dateReceived}"
			+ ", date_required = #{g.dateRequired}"
			+ ", date_recurring = #{g.dateRecurring}"
			+ ", date_discount = #{g.dateDiscount}"
			+ ", posting_code = #{g.postingCode}"
			+ ", vendor_code = #{g.vendorCode}"
			+ ", pay_to_code = #{g.payToCode}"
			+ ", branch_code = #{g.branchCode}"
			+ ", class_code = #{g.classCode}"
			+ ", approval_code = #{g.approvalCode}"
			+ ", comment_code = #{g.commenCode}"
			+ ", fob_code = #{g.fobCode}"
			+ ", terms_code = #{g.termsCode}"
			+ ", tax_code = #{g.taxCode}"
			+ ", recurring_code = #{g.recurringCode}"
			+ ", location_code = #{g.locationCode}"
			+ ", payment_code = #{g.paymentCode}"
			+ ", times_accrued = #{g.timesAccrued}"
			+ ", accrual_flag = #{g.accrualFlag}"
			+ ", drop_ship_flag = #{g.dropShipFlag}"
			+ ", posted_flag = #{g.postedFlag}"
			+ ", hold_flag = #{g.holdFlag}"
			+ ", add_cost_flag = #{g.addCostFlag}"
			+ ", approval_flag = #{g.approvalFlag}"
			+ ", recurring_flag = #{g.recurringFlag}"
			+ ", one_time_vend_flag = #{g.oneTimeVendFlag}"
			+ ", one_check_flag = #{g.oneCheckFlag}"
			+ ", amt_gross = #{g.amtGross}"
			+ ", amt_discount = #{g.amtDiscount}"
			+ ", amt_tax = #{g.amtTax}"
			+ ", amt_freight = #{g.amtFreight}"
			+ ", amt_misc = #{g.amtMisc}"
			+ ", amt_net = #{g.amtNet}"
			+ ", amt_paid = #{g.amtPaid}"
			+ ", amt_due = #{g.amtDue}"
			+ ", amt_restock = #{g.amtRestock}"
			+ ", amt_tax_included = #{g.amtTaxIncluded}"
			+ ", frt_calc_tax = #{g.frtCalcTax}"
			+ ", doc_desc = #{g.docDesc}"
			+ ", hold_desc = #{g.holdDesc}"
			+ ", user_id = #{g.userId}"
			+ ", next_serial_id = #{g.nextSerialId}"
			+ ", pay_to_addr1 = #{g.payToAddr1}"
			+ ", pay_to_addr2 = #{g.payToAddr2}"
			+ ", pay_to_addr3 = #{g.payToAddr3}"
			+ ", pay_to_addr4 = #{g.payToAddr4}"
			+ ", pay_to_addr5 = #{g.payToAddr5}"
			+ ", pay_to_addr6 = #{g.payToAddr6}"
			+ ", attention_name = #{g.attentionName}"
			+ ", attention_phone = #{g.attentionPhone}"
			+ ", intercompany_flag = #{g.intercompanyFlag}"
			+ ", company_code = #{g.companyCode}"
			+ ", cms_flag = #{g.cmsFlag}"
			+ ", process_group_num = #{g.processGroupNum}"
			+ ", nat_cur_code = #{g.natCurCode}"
			+ ", rate_type_home = #{g.rateTypeHome}"
			+ ", rate_type_oper = #{g.rateTypeOper}"
			+ ", rate_home = #{g.rateHome}"
			+ ", rate_oper = #{g.rateOper}"
			+ ", net_original_amt = #{g.netOriginalAmt}"
			+ ", org_id = #{g.orgId}"
			)
	void insertTblISApinpchg(@Param("g") InsightIsApinpchg apinpchg);

	@Select("SELECT lpad(CoCode, 3, '0') FROM tblRegisteredCo LEFT OUTER JOIN tblCo_Entities ON SignedCO = tblRegisteredCo.ID WHERE ID = #{signedCo}")
	String getCompanyCode(Integer signedCo);

	@Select("SELECT lpad(CoCode, 3, '0') FROM tblCo_Entities WHERE HoldCo = #{holdCo} AND Active = 1")
	List<String> getCoCodes(String holdCo);

	@Update("<script>"
			+ "<if test='v.isInsert == true'>INSERT INTO</if>"
			+ "<if test='v.isInsert == false'>UPDATE</if>"
			+ " tblISVoucher SET InvoiceID = #{v.invoiceId}"
			+ ", PaymentSeq = #{v.paymentSeq}"
			+ ", PaymentCode = #{v.paymentCode}"
			+ ", VoucherNum = #{v.voucherNum}"
			+ ", DMNum = #{v.dmNum}"
			+ ", ApplyDate = #{v.applyDate}"
			+ ", VoucherAmt = #{v.voucherAmt}"
			+ ", DMAmt = #{v.dmAmt}"
			+ ", Notes = #{v.notes}"
			+ "<if test='v.isInsert == true'>"
			+ ", CreateUser = #{v.createUser}"
			+ ", CreateDate = NOW()"
			+ "</if>"
			+ ", LastUpdUser = #{v.lastUpdUser}"
			+ ", LastUpdDate = NOW()"
			+ "<if test='v.isInsert == false'>WHERE ID = #{v.id}</if>"
			+ "</script>"
			)
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void updateTblVoucher(@Param("v") InsightIsVoucher voucher);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "invoiceId", column = "InvoiceID"),
			@Result(property = "paymentSeq", column = "PaymentSeq"),
			@Result(property = "paymentCode", column = "PaymentCode"),
			@Result(property = "voucherNum", column = "VoucherNum"),
			@Result(property = "dmNum", column = "DMNum"),
			@Result(property = "applyDate", column = "ApplyDate"),
			@Result(property = "voucherAmt", column = "VoucherAmt"),
			@Result(property = "dmAmt", column = "DMAmt"),
			@Result(property = "notes", column = "Notes"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "createDate", column = "CreateDate"),
			@Result(property = "lastUpdUser", column = "LastUpdUser"),
			@Result(property = "lastUpdDate", column = "LastUpdDate"),
	})
	@Select("SELECT ID, InvoiceID, PaymentSeq, PaymentCode, VoucherNum, DMAmt, ApplyDate, VoucherAmt, DMAmt, Notes, CreateUser, CreateDate, LastUpdUser, LastUpdDate"
			+ " FROM tblISVoucher WHERE ID = #{voucherId}"
			)
	InsightIsVoucher getInsightIsVoucher(Integer voucherId);

	@Select("SELECT Description AS GLCode FROM tblGenericCode WHERE CodeType = 'SysDefault' AND CodeCat = 'ISE11AssetMg' AND CodeValue = '0' AND Sequence = 0")
	String getE11AssetMgmtGLCode();

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "sequence", column = "Sequence"),
			@Result(property = "codeValue", column = "CodeValue"),
			@Result(property = "description", column = "Description"),
	})
	@Select("SELECT ID, Sequence, CodeValue, Description FROM tblGenericCode WHERE CodeType = #{codeType} AND CodeCat = #{codeCat}")
	List<InsightGenericCode> getGenericCode1(String codeType, String codeCat);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "sequence", column = "Sequence"),
			@Result(property = "codeValue", column = "CodeValue"),
			@Result(property = "description", column = "Description"),
	})
	@Select("SELECT ID, Sequence, CodeValue, Description FROM tblGenericCode WHERE CodeType = #{codeType} AND CodeCat = #{codeCat} AND CodeValue = #{codeValue}")
	List<InsightGenericCode> getGenericCode2(String codeType, String codeCat, String codeValue);

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "sequence", column = "Sequence"),
		@Result(property = "codeValue", column = "CodeValue"),
		@Result(property = "description", column = "Description"),
	})
	@Select("SELECT ID, Sequence, CodeValue, Description FROM tblGenericCode WHERE CodeType = #{codeType} AND CodeCat = #{codeCat} AND FilterCode = #{filterCode}")
	List<InsightGenericCode> getGenericCode3(String codeType, String codeCat, String filterCode);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "identifier", column = "Identifier"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "originalSrId", column = "OriginalSRID"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "newReqId", column = "NewReqID"),
			@Result(property = "newSrId", column = "NewSRID"),
			@Result(property = "newSrProcessState", column = "NewSRProcessState"),
	})
	@Select("SELECT * FROM tblInterCoServOrder WHERE NewISID IS NULL AND NewISProcessState = 'READY'")
	List<InsightInterCoServOrder> getReadyList();

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "year", column = "Year"),
			@Result(property = "month", column = "Month"),
			@Result(property = "custYear", column = "CustYear"),
			@Result(property = "custMonth", column = "CustMonth"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "salesId", column = "SalesID"),
			@Result(property = "custSrId", column = "CustSRID"),
			@Result(property = "invoiceHeaderId", column = "InvoiceHeaderID"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "creditNoteNo", column = "CreditNoteNo"),
			@Result(property = "custCreditNoteNo", column = "CustCreditNoteNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
			@Result(property = "isNo", column = "ISNo"),
			@Result(property = "custIsNo", column = "CustISNo"),
			@Result(property = "region", column = "Region"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "custSignedCo", column = "CustSignedCo"),
			@Result(property = "paidType", column = "PaidType"),
			@Result(property = "charge", column = "Charge"),
			@Result(property = "taxRate", column = "TaxRate"),
			@Result(property = "description", column = "Description"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoNetCoServOrderId", column = "InterCoNetCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "Type"),
			@Result(property = "newReqId", column = "NewReqID"),
	})
	@Select("SELECT R.*, (CASE WHEN R.Region = 'CA' THEN D1.PaidType WHEN R.Region = 'BTN' THEN D2.PaidType WHEN R.Region = 'BTNA' THEN D3.PaidType ELSE NULL END) AS PaidType, (CASE WHEN R.Region = 'CA' THEN D1.Charge WHEN R.Region = 'BTN' THEN D2.Charge WHEN R.Region = 'BTNA' THEN D3.Charge ELSE NULL END) AS Charge, (CASE WHEN R.Region = 'CA' THEN D1.TaxRate WHEN R.Region = 'BTN' THEN D2.TaxRate WHEN R.Region = 'BTNA' THEN NULL END) AS TaxRate, (CASE WHEN R.Region = 'CA' THEN D1.Description WHEN R.Region = 'BTN' THEN D2.Description WHEN R.Region = 'BTNA' THEN D3.Description ELSE NULL END) AS Description, S.ID AS InterCoServOrderID, NS.ID AS InterCoNetCoServOrderID, IFNULL(S.Type,NS.Type) AS Type, IFNULL(S.NewReqID,NS.NewReqID) AS NewReqID FROM tblInterCoInvcCreditRpt R LEFT JOIN tblInvoiceHeader H1 ON R.InvoiceHeaderID = H1.ID AND R.Region = 'CA' LEFT JOIN tblInvoiceDetail D1 ON R.InvoiceDetailID = D1.AutoIncID AND R.Region = 'CA' LEFT JOIN tblInvoiceHeader_BTN H2 ON R.InvoiceHeaderID = H2.ID AND R.Region = 'BTN' LEFT JOIN tblInvoiceDetail_BTN D2 ON R.InvoiceDetailID = D2.AutoIncID AND R.Region = 'BTN' LEFT JOIN tblInvoiceHeader_BTNA H3 ON R.InvoiceHeaderID = H3.ID AND R.Region = 'BTNA' LEFT JOIN tblInvoiceDetail_BTNA D3 ON R.InvoiceDetailID = D3.AutoIncID AND R.Region = 'BTNA' LEFT OUTER JOIN tblInterCoServOrder S ON R.SalesID = S.NewSRID LEFT OUTER JOIN tblInterCoNetCoServOrder NS ON R.SalesID = NS.NewSRID WHERE R.ISNo IS NULL AND R.ISProcessState IS NULL AND R.ProcessStatus = 'DONE' AND R.RptType = 'INVC' ORDER BY R.InvcLegalNo")
	List<InsightInterCoInvcCreditRpt> getMappingList();
/*
	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "year", column = "Year"),
			@Result(property = "month", column = "Month"),
			@Result(property = "custYear", column = "CustYear"),
			@Result(property = "custMonth", column = "CustMonth"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "salesId", column = "SalesID"),
			@Result(property = "custSrId", column = "CustSRID"),
			@Result(property = "invoiceHeaderId", column = "InvoiceHeaderID"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "creditNoteNo", column = "CreditNoteNo"),
			@Result(property = "custCreditNoteNo", column = "CustCreditNoteNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
			@Result(property = "isNo", column = "ISNo"),
			@Result(property = "custIsNo", column = "CustISNo"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "custSignedCo", column = "CustSignedCo"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "Type"),
			@Result(property = "newReqId", column = "NewReqID"),
	})
	@Select("SELECT R.*, S.ID AS InterCoServOrderID, S.Type, S.NewReqID FROM tblInterCoInvcCreditRpt R LEFT OUTER JOIN tblInterCoServOrder S ON R.SalesID = S.NewSRID WHERE R.ISNo IS NULL AND R.ISProcessState IS NULL AND R.ProcessStatus = 'DONE' AND S.NewISID IS NULL AND S.NewISProcessState = 'DONE' ORDER BY R.SalesID, R.InvcLegalNo")
	List<InsightInterCoInvcCreditRpt> getMappingV2List();

	List<InsightInterCoInvcCreditRpt> getMappingDetailList();
*/
	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "rptType", column = "RptType"),
		@Result(property = "genType", column = "GenType"),
		@Result(property = "year", column = "Year"),
		@Result(property = "month", column = "Month"),
		@Result(property = "custYear", column = "CustYear"),
		@Result(property = "custMonth", column = "CustMonth"),
		@Result(property = "groupType", column = "GroupType"),
		@Result(property = "salesId", column = "SalesID"),
		@Result(property = "custSrId", column = "CustSRID"),
		@Result(property = "invoiceHeaderId", column = "InvoiceHeaderID"),
		@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
		@Result(property = "invcLegalNo", column = "InvcLegalNo"),
		@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
		@Result(property = "creditNoteNo", column = "CreditNoteNo"),
		@Result(property = "custCreditNoteNo", column = "CustCreditNoteNo"),
		@Result(property = "cnLegalNo", column = "CNLegalNo"),
		@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
		@Result(property = "isNo", column = "ISNo"),
		@Result(property = "custIsNo", column = "CustISNo"),
		@Result(property = "region", column = "Region"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "custSignedCo", column = "CustSignedCo"),
		@Result(property = "paidType", column = "PaidType"),
		@Result(property = "charge", column = "Charge"),
		@Result(property = "taxRate", column = "TaxRate"),
		@Result(property = "description", column = "Description"),
		@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
		@Result(property = "interCoNetCoServOrderId", column = "InterCoNetCoServOrderID"),
		@Result(property = "interCoServOrderType", column = "Type"),
		@Result(property = "newReqId", column = "NewReqID"),
	})
	@Select("SELECT R.*, (CASE WHEN R.Region = 'CA' THEN IC1.Charge WHEN R.Region = 'BTN' THEN IC2.Charge WHEN R.Region = 'BTNA' THEN IC3.Charge ELSE NULL END) AS Charge, (CASE WHEN R.Region = 'CA' THEN IC1.TaxRate WHEN R.Region = 'BTN' THEN NULL WHEN R.Region = 'BTNA' THEN NULL END) AS TaxRate, (CASE WHEN R.Region = 'CA' THEN (CASE WHEN IC1.ContractDesc LIKE 'Tax%' THEN IC1.ContractDesc ELSE IC1.Description END) WHEN R.Region = 'BTN' THEN (CASE WHEN IC2.ContractDesc LIKE 'Tax%' THEN IC2.ContractDesc ELSE IC2.Description END) WHEN R.Region = 'BTNA' THEN (CASE WHEN IC3.ContractDesc LIKE 'Tax%' THEN IC3.ContractDesc ELSE IC3.Description END) ELSE NULL END) AS Description, S.ID AS InterCoServOrderID, NS.ID AS InterCoNetCoServOrderID, IFNULL(S.Type,NS.Type) AS Type, IFNULL(S.NewReqID,NS.NewReqID) AS NewReqID FROM tblInterCoInvcCreditRpt R LEFT JOIN tblInvoiceCredit IC1 ON IC1.InvoiceHeaderID = R.InvoiceHeaderID AND IC1.CreditNoteNo = R.CreditNoteNo AND IC1.SaleID = R.SalesID AND R.Region = 'CA' LEFT JOIN tblInvoiceCredit_BTN IC2 ON IC2.InvoiceHeaderID = R.InvoiceHeaderID AND IC2.CreditNoteNo = R.CreditNoteNo AND IC2.SaleID = R.SalesID AND R.Region = 'BTN' LEFT JOIN tblInvoiceCredit_BTNA IC3 ON IC3.InvoiceHeaderID = R.InvoiceHeaderID AND IC3.CreditNoteNo = R.CreditNoteNo AND IC3.SaleID = R.SalesID AND R.Region = 'BTNA' LEFT OUTER JOIN tblInterCoServOrder S ON R.SalesID = S.NewSRID LEFT OUTER JOIN tblInterCoNetCoServOrder NS ON R.SalesID = NS.NewSRID WHERE R.ISNo IS NULL AND R.ISProcessState IS NULL AND R.ProcessStatus = 'DONE' AND R.RptType = 'CN' ORDER BY R.CNLegalNo")
	List<InsightInterCoInvcCreditRpt> getCNMappingList();

	@Update("UPDATE tblInterCoServOrder SET NewISProcessState = #{state}, ProcessRemark = #{remark}, ProcessDate = NOW(), NewISID = #{newIsId} WHERE ID = #{id}")
	void logTblInterCoServOrder(String state, String remark, Integer newIsId, Integer id);

	@Update("UPDATE tblInterCoInvcCreditRpt SET ISProcessState = #{state}, ISProcessRemark = #{remark}, ISNo = #{newIsId} WHERE ID = #{id}")
	void logTblInterCoInvcCreditRpt(String state, String remark, String newIsId, Integer id);

	@Insert("INSERT INTO tblInterCoServOrderCreateIS SET recordDate = NOW()"
			+ ", Identifier = #{i.identifier}"
			+ ", InterCoInvcCreditRptID = #{i.interCoInvcCreditRptId}"
			+ ", InvcDtlPaidType = #{i.invcDtlPaidType}"
			+ ", InvcDtlCharge = #{i.invcDtlCharge}"
			+ ", InvcDtlTaxRate = #{i.invcDtlTaxRate}"
			+ ", InvcDtlDescription = #{i.invcDtlDescription}"
			+ ", InterCoServOrderID = #{i.interCoServOrderId}"
			+ ", InterCoNetCoServOrderID = #{i.interCoNetCoServOrderId}"
			+ ", InterCoServOrderType = #{i.interCoServOrderType}"
			+ ", ReqID = #{i.reqId}"
			+ ", CostItemID = #{i.costItemId}"
			+ ", ReceiptID = #{i.receiptId}"
			)
	void insertInterCoServOrderCreateIs(@Param("i") InsightInterCoServOrderCreateIs createIs);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "InterCoServOrderType"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiptId", column = "ReceiptID"),
			@Result(property = "newIsId", column = "NewISID"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "sourceSignedCo", column = "SourceSignedCo"),
			@Result(property = "targetSignedCo", column = "TargetSignedCo"),
			@Result(property = "newSrId", column = "NewSRID"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "createUser", column = "CreateUser"),
	})
	@Select("SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, S.NewSRID, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser FROM tblInterCoServOrderCreateIS I, tblInterCoServOrder S, tblPCReceipts R, tblPCCostItem C, tblPCReqHeader H WHERE I.InterCoServOrderID = S.ID AND I.ReceiptID = R.ID AND R.CostItemID = C.ID AND I.ReqID = H.ID AND R.DateFrom < NOW() AND R.ConfirmFlag = 1 AND I.ProcessState IS NULL")
	List<InsightInterCoServOrderCreateIs> getProcessList();

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "InterCoServOrderType"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiptId", column = "ReceiptID"),
			@Result(property = "newIsId", column = "NewISID"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "sourceSignedCo", column = "SourceSignedCo"),
			@Result(property = "targetSignedCo", column = "TargetSignedCo"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "createUser", column = "CreateUser"),
	})
	@Select("SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser FROM tblInterCoServOrderCreateIS I, tblInterCoServOrder S, tblPCReceipts R, tblPCCostItem C, tblPCReqHeader H WHERE I.InterCoServOrderID = S.ID AND I.ReceiptID = R.ID AND R.CostItemID = C.ID AND I.ReqID = H.ID AND R.DateFrom < #{execDate} AND R.ConfirmFlag = 1 AND I.ProcessState IS NULL")
	List<InsightInterCoServOrderCreateIs> getProcessListWithDate(Date execDate);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "interCoInvcCreditRptId", column = "InterCoInvcCreditRptId"),
			@Result(property = "invcDtlPaidType", column = "InvcDtlPaidType"),
			@Result(property = "invcDtlCharge", column = "InvcDtlCharge"),
			@Result(property = "invcDtlTaxRate", column = "InvcDtlTaxRate"),
			@Result(property = "invcDtlDescription", column = "InvcDtlDescription"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoNetCoServOrderId", column = "InterCoNetCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "InterCoServOrderType"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiptId", column = "ReceiptID"),
			@Result(property = "newIsId", column = "NewISID"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "sourceSignedCo", column = "SourceSignedCo"),
			@Result(property = "targetSignedCo", column = "TargetSignedCo"),
			@Result(property = "newSrId", column = "NewSRID"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "region", column = "Region"),
	})
	@Select("SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, S.NewSRID, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser, IC.RptType, IC.GenType, IC.GroupType, IC.InvcLegalNo, IC.CNLegalNo, IC.CustInvoiceHeaderID, IC.CustInvcLegalNo, IC.Region FROM tblInterCoServOrderCreateIS I LEFT OUTER JOIN tblPCReceipts R ON I.ReceiptID = R.ID AND R.ConfirmFlag = 1 LEFT OUTER JOIN tblPCCostItem C ON R.CostItemID = C.ID, tblPCReqHeader H, tblInterCoInvcCreditRpt IC, tblInterCoServOrder S WHERE I.Identifier = #{identifier} AND S.NewReqID = H.ID AND I.InterCoInvcCreditRptID = IC.ID AND I.InterCoServOrderID = S.ID AND I.ProcessState IS NULL AND IC.RptType = 'INVC' UNION SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, S.NewSRID, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser, IC.RptType, IC.GenType, IC.GroupType, IC.InvcLegalNo, IC.CNLegalNo, IC.CustInvoiceHeaderID, IC.CustInvcLegalNo, IC.Region FROM tblInterCoServOrderCreateIS I LEFT OUTER JOIN tblPCReceipts R ON I.ReceiptID = R.ID AND R.ConfirmFlag = 1 LEFT OUTER JOIN tblPCCostItem C ON R.CostItemID = C.ID, tblPCReqHeader H, tblInterCoInvcCreditRpt IC, tblInterCoNetCoServOrder S WHERE I.Identifier = #{identifier} AND S.NewReqID = H.ID AND I.InterCoInvcCreditRptID = IC.ID AND I.InterCoNetCoServOrderID = S.ID AND I.ProcessState IS NULL AND IC.RptType = 'INVC'")
	List<InsightInterCoServOrderCreateIs> getProcessV2List(String identifier);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "interCoInvcCreditRptId", column = "InterCoInvcCreditRptId"),
			@Result(property = "invcDtlPaidType", column = "InvcDtlPaidType"),
			@Result(property = "invcDtlCharge", column = "InvcDtlCharge"),
			@Result(property = "invcDtlTaxRate", column = "InvcDtlTaxRate"),
			@Result(property = "invcDtlDescription", column = "InvcDtlDescription"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoNetCoServOrderId", column = "InterCoNetCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "InterCoServOrderType"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiptId", column = "ReceiptID"),
			@Result(property = "newIsId", column = "NewISID"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "sourceSignedCo", column = "SourceSignedCo"),
			@Result(property = "targetSignedCo", column = "TargetSignedCo"),
			@Result(property = "newSrId", column = "NewSRID"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
			@Result(property = "region", column = "Region"),
	})
	@Select("SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, S.NewSRID, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser, IC.RptType, IC.GenType, IC.GroupType, IC.InvcLegalNo, IC.CNLegalNo, IC.CustInvoiceHeaderID, IC.CustInvcLegalNo, IC.CustCNLegalNo, IC.Region FROM tblInterCoServOrderCreateIS I LEFT OUTER JOIN tblPCReceipts R ON I.ReceiptID = R.ID AND R.ConfirmFlag = 1 LEFT OUTER JOIN tblPCCostItem C ON R.CostItemID = C.ID, tblPCReqHeader H, tblInterCoInvcCreditRpt IC, tblInterCoServOrder S WHERE I.Identifier = #{identifier} AND S.NewReqID = H.ID AND I.InterCoInvcCreditRptID = IC.ID AND I.InterCoServOrderID = S.ID AND I.ProcessState IS NULL AND IC.RptType = 'CN' UNION SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, S.NewSRID, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser, IC.RptType, IC.GenType, IC.GroupType, IC.InvcLegalNo, IC.CNLegalNo, IC.CustInvoiceHeaderID, IC.CustInvcLegalNo, IC.CustCNLegalNo, IC.Region FROM tblInterCoServOrderCreateIS I LEFT OUTER JOIN tblPCReceipts R ON I.ReceiptID = R.ID AND R.ConfirmFlag = 1 LEFT OUTER JOIN tblPCCostItem C ON R.CostItemID = C.ID, tblPCReqHeader H, tblInterCoInvcCreditRpt IC, tblInterCoNetCoServOrder S WHERE I.Identifier = #{identifier} AND S.NewReqID = H.ID AND I.InterCoInvcCreditRptID = IC.ID AND I.InterCoNetCoServOrderID = S.ID AND I.ProcessState IS NULL AND IC.RptType = 'CN'")
	List<InsightInterCoServOrderCreateIs> getProcessV2CreditNoteList(String identifier);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "interCoInvcCreditRptId", column = "InterCoInvcCreditRptId"),
			@Result(property = "interCoServOrderId", column = "InterCoServOrderID"),
			@Result(property = "interCoServOrderType", column = "InterCoServOrderType"),
			@Result(property = "reqId", column = "ReqID"),
			@Result(property = "costItemId", column = "CostItemID"),
			@Result(property = "receiptId", column = "ReceiptID"),
			@Result(property = "newIsId", column = "NewISID"),
			@Result(property = "receiveQty", column = "ReceiveQty"),
			@Result(property = "dateFrom", column = "DateFrom"),
			@Result(property = "dateTo", column = "DateTo"),
			@Result(property = "unitCost", column = "UnitCost"),
			@Result(property = "itemStatus", column = "ItemStatus"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "sourceSignedCo", column = "SourceSignedCo"),
			@Result(property = "targetSignedCo", column = "TargetSignedCo"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "vendorCode", column = "VendorCode"),
			@Result(property = "description", column = "Description"),
			@Result(property = "poNum", column = "PONum"),
			@Result(property = "createUser", column = "CreateUser"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
	})
	@Select("SELECT I.*, R.ReceiveQty, R.DateFrom, R.DateTo, C.UnitCost, C.ItemStatus, H.SignedCo, S.SourceSignedCo, S.TargetSignedCo, H.Currency, H.VendorCode, H.Description, H.PONum, H.CreateUser, IC.RptType, IC.GroupType, IC.InvcLegalNo, IC.CNLegalNo FROM tblInterCoServOrderCreateIS I, tblInterCoInvcCreditRpt IC, tblInterCoServOrder S, tblPCReceipts R, tblPCCostItem C, tblPCReqHeader H WHERE I.InterCoInvcCreditRptID = IC.ID AND I.InterCoServOrderID = S.ID AND I.ReceiptID = R.ID AND R.CostItemID = C.ID AND I.ReqID = H.ID AND R.DateFrom < #{execDate} AND R.ConfirmFlag = 1 AND I.ProcessState IS NULL")
	List<InsightInterCoServOrderCreateIs> getProcessV2ListWithDate(Date execDate);

	@Update("UPDATE tblInterCoServOrderCreateIS SET ProcessDate = NOW(), ProcessState = #{state}, ProcessRemark = #{remark}, NewISID = #{newIsId} WHERE ID = #{id}")
	void logTblInterCoServOrderCreateIs(String state, String remark, Integer newIsId, Integer id);

	@Select("SELECT TaxCode FROM tblInterCoServOrderTaxMapping WHERE SourceSignedCo = #{sourceSignedCo} AND TargetSignedCo = #{targetSignedCo} AND InterCoServOrderType = #{interCoServOrderType} AND InvoiceType = #{invoiceType} LIMIT 1")
	String getInterCoServOrderTaxCode(Integer sourceSignedCo, Integer targetSignedCo, String interCoServOrderType, String invoiceType);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "year", column = "Year"),
			@Result(property = "month", column = "Month"),
			@Result(property = "custYear", column = "CustYear"),
			@Result(property = "custMonth", column = "CustMonth"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "salesId", column = "SalesID"),
			@Result(property = "custSrId", column = "CustSRID"),
			@Result(property = "invoiceHeaderId", column = "InvoiceHeaderID"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "creditNoteNo", column = "CreditNoteNo"),
			@Result(property = "custCreditNoteNo", column = "CustCreditNoteNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
			@Result(property = "isNo", column = "ISNo"),
			@Result(property = "custIsNo", column = "CustISNo"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "custSignedCo", column = "CustSignedCo"),
			@Result(property = "charge", column = "Charge"),
			@Result(property = "description", column = "Description"),
	})
	@Select("SELECT R.*, (CASE WHEN R.Region = 'CA' THEN D1.Charge WHEN R.Region = 'BTN' THEN D2.Charge WHEN R.Region = 'BTNA' THEN D3.Charge ELSE NULL END) AS Charge, (CASE WHEN R.Region = 'CA' THEN D1.Description WHEN R.Region = 'BTN' THEN D2.Description WHEN R.Region = 'BTNA' THEN D3.Description ELSE NULL END) AS Description FROM tblInterCoInvcCreditRpt R LEFT JOIN tblInvoiceHeader H1 ON R.InvoiceHeaderID = H1.ID AND R.Region = 'CA' LEFT JOIN tblInvoiceDetail D1 ON R.InvoiceDetailID = D1.AutoIncID AND R.Region = 'CA' LEFT JOIN tblInvoiceHeader_BTN H2 ON R.InvoiceHeaderID = H2.ID AND R.Region = 'BTN' LEFT JOIN tblInvoiceDetail_BTN D2 ON R.InvoiceDetailID = D2.AutoIncID AND R.Region = 'BTN' LEFT JOIN tblInvoiceHeader_BTNA H3 ON R.InvoiceHeaderID = H3.ID AND R.Region = 'BTNA' LEFT JOIN tblInvoiceDetail_BTNA D3 ON R.InvoiceDetailID = D3.AutoIncID AND R.Region = 'BTNA' WHERE R.SalesID = #{salesId} AND R.InvcLegalNo = #{invcLegalNo} AND R.RptType = 'INVC'")
	List<InsightInterCoInvcCreditRpt> getInvcCreditRptList(Integer salesId, String invcLegalNo);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "rptType", column = "RptType"),
			@Result(property = "genType", column = "GenType"),
			@Result(property = "year", column = "Year"),
			@Result(property = "month", column = "Month"),
			@Result(property = "custYear", column = "CustYear"),
			@Result(property = "custMonth", column = "CustMonth"),
			@Result(property = "groupType", column = "GroupType"),
			@Result(property = "salesId", column = "SalesID"),
			@Result(property = "custSrId", column = "CustSRID"),
			@Result(property = "invoiceHeaderId", column = "InvoiceHeaderID"),
			@Result(property = "custInvoiceHeaderId", column = "CustInvoiceHeaderID"),
			@Result(property = "invcLegalNo", column = "InvcLegalNo"),
			@Result(property = "custInvcLegalNo", column = "CustInvcLegalNo"),
			@Result(property = "creditNoteNo", column = "CreditNoteNo"),
			@Result(property = "custCreditNoteNo", column = "CustCreditNoteNo"),
			@Result(property = "cnLegalNo", column = "CNLegalNo"),
			@Result(property = "custCnLegalNo", column = "CustCNLegalNo"),
			@Result(property = "isNo", column = "ISNo"),
			@Result(property = "custIsNo", column = "CustISNo"),
			@Result(property = "signedCo", column = "SignedCo"),
			@Result(property = "custSignedCo", column = "CustSignedCo"),
	})
	@Select("SELECT R.* FROM tblInterCoInvcCreditRpt R LEFT OUTER JOIN tblInterCoServOrderISLine L ON R.ID = L.InterCoInvcCreditRptID WHERE R.ISNo IS NOT NULL AND R.RptType = 'INVC' AND L.ID IS NULL")
	List<InsightInterCoInvcCreditRpt> getInvcCreditRptIsList();

	@Results({
		@Result(property = "id", column = "ID"),
		@Result(property = "invcLegalNo", column = "InvcLegalNo"),
		@Result(property = "invoiceId", column = "InvoiceID"),
		@Result(property = "invoiceAmount", column = "InvoiceAmount"),
		@Result(property = "unmatchedAmount", column = "UnmatchedAmount"),
		@Result(property = "invoiceStatus", column = "InvoiceStatus"),
		@Result(property = "invCurrentStep", column = "InvCurrentStep"),
		@Result(property = "signedCo", column = "SignedCo"),
		@Result(property = "currency", column = "Currency"),
		@Result(property = "createDate", column = "CreateDate"),
		@Result(property = "lastUpdateDate", column = "LastUpdateDate"),
	})
	@Select("<script>SELECT * FROM tblInterCoServOrderIS WHERE<if test='invcLegalNo == null'> invCurrentStep IS NULL OR invCurrentStep &lt; 13</if><if test='invcLegalNo != null'> InvcLegalNo = #{invcLegalNo}</if></script>")
	List<InsightInterCoServOrderIs> getInterCoServOrderIsList(String invcLegalNo);

	@Insert("INSERT INTO tblInterCoServOrderIS (InvcLegalNo, InvoiceID, InvoiceAmount, UnmatchedAmount, InvoiceStatus, InvCurrentStep, SignedCo, Currency, CreateDate, LastUpdateDate) VALUES (#{is.invcLegalNo}, #{is.invoiceId}, #{is.invoiceAmount}, #{is.unmatchedAmount}, #{is.invoiceStatus}, #{is.invCurrentStep}, #{is.signedCo}, #{is.currency}, NOW(), NOW())")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insertInterCoServOrderIs(@Param("is") InsightInterCoServOrderIs is);

	@Insert("INSERT INTO tblInterCoServOrderISLine (InterCoServOrderISID, InterCoInvcCreditRptID, CreateDate) VALUES (#{line.interCoServOrderIsId}, #{line.interCoInvcCreditRptId}, NOW())")
	void insertInterCoServOrderIsLine(@Param("line") InsightInterCoServOrderIsLine line);

	@Select("SELECT SUM(ROUND(IFNULL(MR.MatchQty * C.UnitCost,0),2)) FROM tblISInvoice I LEFT OUTER JOIN tblISInvLine IL ON I.ID = IL.InvoiceID LEFT OUTER JOIN tblISMatchCI M ON IL.ID = M.InvLineID LEFT OUTER JOIN tblISMatchReceipt MR ON M.ID = MR.CIMatchID LEFT OUTER JOIN tblPCReceipts R ON R.ID = MR.ReceiptID LEFT OUTER JOIN tblPCCostItem C ON C.ID = R.CostItemID WHERE I.ID = #{invoiceId}")
	BigDecimal getIsMatchedAmount(Integer invoiceId);

	@Update("UPDATE tblInterCoServOrderIS SET InvoiceAmount = #{is.invoiceAmount}, UnmatchedAmount = #{is.unmatchedAmount}, InvoiceStatus = #{is.invoiceStatus}, InvCurrentStep = #{is.invCurrentStep}, SignedCo = #{is.signedCo}, Currency = #{is.currency}, LastUpdateDate = NOW() WHERE ID = #{is.id}")
	void updateInterCoServOrderIs(@Param("is") InsightInterCoServOrderIs is);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "identifier", column = "Identifier"),
			@Result(property = "recordDate", column = "RecordDate"),
			@Result(property = "processDate", column = "ProcessDate"),
			@Result(property = "processState", column = "ProcessState"),
			@Result(property = "processRemark", column = "ProcessRemark"),
			@Result(property = "chargeToCompany", column = "ChargeToCompany"),
			@Result(property = "vendor", column = "Vendor"),
			@Result(property = "payTo", column = "PayTo"),
			@Result(property = "paymentType", column = "PaymentType"),
			@Result(property = "invoiceNumber", column = "InvoiceNumber"),
			@Result(property = "invoiceReceiveDate", column = "InvoiceReceiveDate"),
			@Result(property = "invoiceDate", column = "InvoiceDate"),
			@Result(property = "paymentDueDate", column = "PaymentDueDate"),
			@Result(property = "currency", column = "Currency"),
			@Result(property = "invoiceAmount", column = "InvoiceAmount"),
			@Result(property = "totalTaxAmount", column = "TotalTaxAmount"),
			@Result(property = "ItemDescription", column = "ItemDescription"),
			@Result(property = "periodFrom", column = "PeriodFrom"),
			@Result(property = "periodTo", column = "PeriodTo"),
			@Result(property = "quantity", column = "Quantity"),
			@Result(property = "vendorReference", column = "VendorReference"),
			@Result(property = "poNumber", column = "PONumber"),
			@Result(property = "chargedAmount", column = "ChargedAmount"),
			@Result(property = "disputeAmount", column = "DisputeAmount"),
			@Result(property = "transactionCost", column = "TransactionCost"),
			@Result(property = "taxCode", column = "TaxCode"),
			@Result(property = "taxRate", column = "TaxRate"),
			@Result(property = "calculatedTaxAmount", column = "CalculatedTaxAmount"),
			@Result(property = "newInvoiceId", column = "NewInvoiceID"),
	})
	@Select("SELECT * FROM tblISInvoiceUpload WHERE ProcessState IS NULL AND Identifier = #{identifier} ORDER BY ID")
	List<InsightIsInvoiceUpload> getUnprocessedRecords(String identifier);

	@Update("<script>UPDATE tblISInvoiceUpload SET ProcessState = #{state}, ProcessRemark = #{remark}, ProcessDate = NOW()<if test='newInvoiceId != null'>, NewInvoiceID = #{newInvoiceId}</if>, UpdatedDate = NOW() WHERE ID = #{id}</script>")
	void logTblISInvoiceUpload(String state, String remark, Integer newInvoiceId, Integer id);

	@Update("UPDATE tblISInvoiceUpload SET ProcessDate = NOW(), UpdatedDate = NOW() WHERE Identifier = #{identifier} AND ProcessState IS NULL")
	void updateTblISInvoiceUploadProcessDate(String identifier);

	@Results({
		@Result(property = "coCode", column = "CoCode"),
		@Result(property = "signedCo", column = "SignedCo"),
	})
	@Select("SELECT LPAD(CoCode, 3, '0') CoCode, SignedCo FROM tblCo_Entities WHERE Active = 1 AND CoCode IS NOT NULL AND SignedCo > 0")
	List<InsightCoEntities> getAllCoCodes();

	@Select("SELECT DISTINCT(EpicorCode) FROM tblVendor WHERE EpicorCode IS NOT NULL AND LENGTH(EpicorCode) > 0")
	List<String> getAllVendors();

	@Results({
		@Result(property = "company", column = "COMPANY"),
		@Result(property = "name", column = "NAME"),
	})
	@Select("SELECT DISTINCT COMPANY, NAME FROM tblEpicorPayMethod")
	List<InsightEpicorPayMethod> getAllPayMethods();

	@Select("SELECT DISTINCT CodeValue FROM tblGenericCode WHERE CodeType = 'CompCurr' AND ActiveFlag = 1")
	List<String> getAllCurrencies();

	@Select("SELECT Filter1 FROM tblStaffGps WHERE GroupID = 'ISC' AND LoginName = #{loginName} LIMIT 1")
	String getUserSignedCompany(String loginName);

	@Select("SELECT ID FROM tblISInvoice WHERE SignedCo = #{signedCo} AND VendorCode = #{vendorCode} AND Currency = #{currency} ORDER BY CreateDate DESC LIMIT 1")
	Integer getSimilarLatestInvoiceID(Integer signedCo, String vendorCode, String currency);

	@Results({
			@Result(property = "id", column = "ID"),
			@Result(property = "levelInd", column = "LevelInd"),
			@Result(property = "referenceID", column = "ReferenceID"),
			@Result(property = "sequence", column = "Sequence"),
			@Result(property = "role", column = "Role"),
			@Result(property = "actionUser", column = "ActionUser"),
			@Result(property = "statusName", column = "StatusName"),
			@Result(property = "amount1", column = "Amount1"),
			@Result(property = "amount2", column = "Amount2"),
			@Result(property = "filter1", column = "Filter1"),
	})
	@Select("SELECT AF.ID, AF.LevelInd, AF.ReferenceID, AF.SEQUENCE, AF.ROLE, IF(SI.DateQuit IS NULL, AF.ActionUser, '') AS ActionUser, AF.StatusName, AF.Amount1, AF.Amount2, AF.Filter1 FROM tblPCActFlow AF LEFT OUTER JOIN tblStaffInfo SI ON AF.ActionUser = SI.LoginName WHERE LevelInd = 'IS' AND ReferenceID = #{invoiceID}")
	List<InsightPcActFlow> getInsightPcActFlowByInvoiceID(String invoiceID);

}
