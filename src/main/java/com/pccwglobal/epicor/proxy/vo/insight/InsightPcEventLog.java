package com.pccwglobal.epicor.proxy.vo.insight;

import java.util.Date;

import lombok.Data;

@Data
public class InsightPcEventLog {

	private Integer id;
	private String levelInd;
	private Integer referenceID;
	private Date logDate;
	private String logUser;
	private String docType;
	private String action;
	private String description;
	private String attachment;
	private String filter1;

}
