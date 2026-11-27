package com.pccwglobal.epicor.proxy.vo.insight;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class InsightPcSupCntNovParentChild {

	private Integer id;
	private String identifier;
	private Date processDate;
	private String processState;
	private String processRemark;
	private Integer originalCostItemId;
	private Integer parentCostItemId;
	private Integer childCostItemId;
	private Date startDate;
	private Date endDate;
	private String itemStatus;
	private Date termDate;
	private InsightCostItem ci;
	private PCReqDetail detail;
	private BigDecimal matchedQty;
	private Date lastPaidDate;
	private BigDecimal missedQty;
	private Integer newCostItemId;
	private BigDecimal newCostItemQty;
	public boolean needNovate(Date effectiveDate) {
		if (effectiveDate == null)
			return false;
		if (itemStatus != null && "Void".equals(itemStatus.trim()))
			return false;
		if (termDate == null) {
			if (endDate == null)
				return true;
			else {
				if (endDate.compareTo(effectiveDate) < 0)
					return false;
				else {
					if (lastPaidDate != null && lastPaidDate.compareTo(endDate) >= 0)
						return false;
					return true;
				}
			}
		}
		else {
			if (termDate.compareTo(effectiveDate) < 0)
				return false;
			else {
				if (lastPaidDate != null && lastPaidDate.compareTo(termDate) >= 0)
					return false;
				return true;
			}
		}
	}

}
