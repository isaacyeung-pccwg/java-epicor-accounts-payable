package com.pccwglobal.epicor.proxy.web.controller.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Validated
public class CreatePrHeaderRequest {
    private Integer signedCo;
    private String costType;
    private String vendorCode;
    private String description;
    private String currency;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date requestDate;
    private Integer urgentFlag;
    private String justification;
    private String poLoc;
    private String shipToLoc;
    private String termsCode;
    private String createSource;
    private Integer afterTheFactFlag;
    private Integer sourceId;
    private Integer budgetId;
    private String gspStaff;
    private String gspFlag;
    private String poFlag;
    private String lisPoNum;
    private BigDecimal exrateUsd;
    private String createdUser;

    List<CreatePrDetailRequest> details = new ArrayList<>();
}
