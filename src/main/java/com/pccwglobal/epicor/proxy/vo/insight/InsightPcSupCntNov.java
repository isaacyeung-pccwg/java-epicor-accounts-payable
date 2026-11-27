package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightPcSupCntNov {

	private Integer id;
	private String identifier;
	private Date recordDate;
	private Date processDate;
	private String processState;
	private String processRemark;
	private Integer costItemId;
	private Integer reqId;
	private String vendorCode;
	private BigDecimal matchedQty;
	private Date lastPaidDate;
	private BigDecimal missedQty;
	private Integer newSignedCo;
	private String newCcc;
	private Date effectiveDate;
	private Integer newCostItemId;
	private BigDecimal newCostItemQty;
	private Integer newReqId;
	private String newPoNum;
	private InsightCostItem ci;
	private PCReqDetail detail;

}
