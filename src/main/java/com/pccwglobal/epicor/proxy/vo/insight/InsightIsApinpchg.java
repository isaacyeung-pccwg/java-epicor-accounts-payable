package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class InsightIsApinpchg {

	private Integer id;
	private Integer isid;
	private String identifier;
	private Date handshakeDate;
	private String lastUpdUser;
	private String processed;
	private Integer voucherId;
	private String invoiceComment;
	private String trxCtrlNum;
	private Integer trxType;
	private String docCtrlNum;
	private String applyToNum;
	private String userTrxTypeCode;
	private String batchCode;
	private String poCtrlNum;
	private String vendOrderNum;
	private String ticketNum;
	private Date dateApplied;
	private Date dateAging;
	private Date dateDue;
	private Date dateDoc;
	private Date dateEntered;
	private Date dateReceived;
	private Date dateRequired;
	private Date dateRecurring;
	private Date dateDiscount;
	private String postingCode;
	private String vendorCode;
	private Integer vendorNum;
	private String payToCode;
	private String branchCode;
	private String classCode;
	private String approvalCode;
	private String commenCode;
	private String fobCode;
	private String termsCode;
	private String taxCode;
	private String recurringCode;
	private String locationCode;
	private String paymentCode;
	private Integer timesAccrued;
	private Integer accrualFlag;
	private Integer dropShipFlag;
	private Boolean postedFlag;
	private Integer holdFlag;
	private Integer addCostFlag;
	private Integer approvalFlag;
	private Integer recurringFlag;
	private Integer oneTimeVendFlag;
	private Integer oneCheckFlag;
	private BigDecimal amtGross;
	private BigDecimal amtDiscount;
	private BigDecimal amtTax;
	private BigDecimal amtFreight;
	private BigDecimal amtMisc;
	private BigDecimal amtNet;
	private BigDecimal amtPaid;
	private BigDecimal amtDue;
	private BigDecimal amtRestock;
	private BigDecimal amtTaxIncluded;
	private BigDecimal frtCalcTax;
	private String docDesc;
	private String holdDesc;
	private Integer userId;
	private Integer nextSerialId;
	private String payToAddr1;
	private String payToAddr2;
	private String payToAddr3;
	private String payToAddr4;
	private String payToAddr5;
	private String payToAddr6;
	private String attentionName;
	private String attentionPhone;
	private Integer intercompanyFlag;
	private String companyCode;
	private Integer cmsFlag;
	private String processGroupNum;
	private String natCurCode;
	private String rateTypeHome;
	private String rateTypeOper;
	private BigDecimal rateHome;
	private BigDecimal rateOper;
	private BigDecimal netOriginalAmt;
	private String orgId;

}
