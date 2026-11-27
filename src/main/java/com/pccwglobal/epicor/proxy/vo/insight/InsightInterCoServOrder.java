package com.pccwglobal.epicor.proxy.vo.insight;

import java.util.Date;

import lombok.Data;

@Data
public class InsightInterCoServOrder {

	private Integer id;
	private String identifier;
	private Date recordDate;
	private Date processDate;
	private String processState;
	private String processRemark;
	private Integer originalSrId;
	private Integer originalCostAnalHeaderId;
	private String type;
	private Integer signedCo;
	private Integer vendorCode;
	private Integer newReqId;
	private String newReqProcessState;
	private Integer newSrId;
	private String newSrProcessState;
	private Integer newIsId;
	private String newIsProcessState;

}
