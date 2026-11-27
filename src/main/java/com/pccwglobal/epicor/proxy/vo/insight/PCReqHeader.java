package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PCReqHeader {
  private Integer id;
  private Integer projectId;
  private Integer signedCo;
  private String costType;
  private String vendorType;
  private String vendorCode;
  private String description;
  private Integer poFlag;
  private String currency;
  private BigDecimal exRateUsd;
  private String poNum;
  private Integer poLineNum;
  private String lispoNum;
  private Date poDate;
  private String vendorName;
  private String reqStatus;
  private Integer currentStep;
  private String createUser;
  private Date createDate;
  private String lastUpdUser;
  private Date lastUpdDate;
  private Date requestDate;
  private Integer urgentFlag;
  private BigDecimal totalAmt;
  private BigDecimal totalAmtUsd;
  private String justification;
  private String poLoc;
  private String shipToLoc;
  private String shipToLocAdd1;
  private String shipToLocAdd2;
  private String shipToLocAdd3;
  private String shipToLocAdd4;
  private String shipToLocAdd5;
  private String shipToLocName;
  private String shipToLocCity;
  private String shipToLocState;
  private String shipToLocZip;
  private String termsCode;
  private String createSource;
  private Integer afterTheFactFlag;
  private Integer sourceId;
  private Integer budgetId;
  private BigDecimal capexUsd;
  private BigDecimal opexUsd;
  private String gspStaff;
  private String gspFlag;
}
