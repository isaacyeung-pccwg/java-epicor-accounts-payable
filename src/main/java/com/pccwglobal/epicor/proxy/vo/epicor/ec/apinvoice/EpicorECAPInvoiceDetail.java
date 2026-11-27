package com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorECAPInvoiceDetail {
    @JsonProperty("Company")
    private String company;

    @JsonProperty("VendorNum")
    private Integer vendorNum;

    @JsonProperty("InvoiceNum")
    private String invoiceNum;

    @JsonProperty("InvoiceLine")
    private Integer invoiceLine;

    @JsonProperty("LineType")
    private String lineType = "M";

    @JsonProperty("Description")
    private String description;

    @JsonProperty("DocScrUnitCost")
    private BigDecimal docScrUnitCost;

    @JsonProperty("ScrUnitCost")
    private BigDecimal scrUnitCost;

    @JsonProperty("ScrOurQty")
    private BigDecimal scrOurQty;

    @JsonProperty("ScrVendorQty")
    private BigDecimal scrVendorQty;

    @JsonProperty("DocUnitCost")
    private BigDecimal docUnitCost;

    @JsonProperty("UnitCost")
    private BigDecimal unitCost;

    @JsonProperty("OurQty")
    private BigDecimal ourQty;

    @JsonProperty("VendorQty")
    private BigDecimal vendorQty;

    @JsonProperty("PUM")
    private String pum = "EA";

    @JsonProperty("CostPerCode")
    private String costPerCode = "E";
}
