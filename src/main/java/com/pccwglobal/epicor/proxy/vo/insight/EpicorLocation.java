package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.util.Date;

@Data
public class EpicorLocation {
  private String id;
  private String name;
  private String location;
  private String addr1;
  private String addr2;
  private String addr3;
  private String city;
  private String state;
  private String zip;
  private String createdBy;
  private Date createdDate;
  private String updatedBy;
  private Date updatedDate;
  private Integer revId;
  private Integer countryId;
  private Integer activeFlag;
}
