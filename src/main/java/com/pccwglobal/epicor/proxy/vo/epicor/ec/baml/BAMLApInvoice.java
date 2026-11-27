package com.pccwglobal.epicor.proxy.vo.epicor.ec.baml;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BAMLApInvoice {
    @JsonProperty("invoiceNum")
    private String invoiceNum;
    @JsonProperty("voucherNum")
    private String voucherNum;
    @JsonProperty("vendorCode")
    private String vendorCode;
    @JsonProperty("vendorName")
    private String vendorName;
    @JsonProperty("currencyCode")
    private String currencyCode;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JsonProperty("invoiceDate")
    private Date invoiceDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JsonProperty("postDate")
    private Date postDate;
    @JsonProperty("tranAmt")
    private BigDecimal tranAmt;

}
