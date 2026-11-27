package com.pccwglobal.epicor.proxy.web.controller.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class TermCIRequest {
    @JsonProperty("ci_id")
    private Integer ciId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JsonProperty("term_date")
    private Date termDate;

    @JsonProperty("user")
    private String user;
}
