package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorECAPInvoice {
    @JsonProperty("Company")
    private String company;

    @JsonProperty("VendorNum")
    private Integer vendorNum;

    @JsonProperty("InvoiceNum")
    private String invoiceNum;

    @JsonProperty("DebitMemo")
    private Boolean debitMemo = false;

    @JsonProperty("InvoiceDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date invoiceDate;

    @JsonProperty("TermsCode")
    private String termsCode = "0";

    @JsonProperty("DueDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date dueDate;

    @JsonProperty("GroupID")
    private String groupID;

    @JsonProperty("Posted")
    private Boolean posted = false;

    @JsonProperty("Description")
    private String description;

    @JsonProperty("CurrencyCode")
    private String currencyCode;

    @JsonProperty("ApplyDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date applyDate;

    @JsonProperty("ScrInvoiceVendorAmt")
    private BigDecimal scrInvoiceVendorAmt;

    @JsonProperty("ScrDocInvoiceVendorAmt")
    private BigDecimal scrDocInvoiceVendorAmt;

    @JsonProperty("InvoiceVendorAmt")
    private BigDecimal invoiceVendorAmt;

    @JsonProperty("DocInvoiceVendorAmt")
    private BigDecimal docInvoiceVendorAmt;

    @JsonProperty("PayMethodName")
    private String payMethodName;

    @JsonProperty("ReadyToCalc")
    private Boolean readyToCalc = true;

    @JsonProperty("LegalNumber")
    private String legalNumber = "";

    @JsonProperty("APInvDtls")
    private List<EpicorECAPInvoiceDetail> details;
}
