package com.pccwglobal.epicor.proxy.vo.insight;

import lombok.Data;

import java.util.Date;

@Data
public class PCEventLog {
    private Integer id;
    private String levelInd;
    private Integer referenceId;
    private Date logDate;
    private String logUser;
    private String docType;
    private String action;
    private String description;
    private String attachment;
    private String filter1;
    private Boolean hidden;
    private String originalFile;
}
