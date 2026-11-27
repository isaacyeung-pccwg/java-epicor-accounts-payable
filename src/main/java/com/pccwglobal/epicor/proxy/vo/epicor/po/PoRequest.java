package com.pccwglobal.epicor.proxy.vo.epicor.po;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.StringJoiner;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoRequest {

    @JsonProperty("PONum")
    private String poNum;

    @JsonProperty("Company")
    private String company;

    @JsonProperty("EntryPerson")
    private String entryPerson;

    @JsonProperty("OrderDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date orderDate;

    @JsonProperty("DueDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date dueDate;

    @JsonProperty("POType")
    private String poType = "STD";

    @JsonProperty("VendorNum")
    private Integer vendorNum;

    @JsonProperty("BuyerID")
    private String buyerID = "PCCW";

    @JsonProperty("CurrencyCode")
    private String currencyCode;

    @JsonProperty("ShipName")
    private String shipName;

    @JsonProperty("ShipAddress1")
    private String shipAddress1;

    @JsonProperty("ShipAddress2")
    private String shipAddress2;

    @JsonProperty("ShipAddress3")
    private String shipAddress3;

    @JsonProperty("ShipCity")
    private String shipCity;

    @JsonProperty("ShipState")
    private String shipState;

    @JsonProperty("ShipCountry")
    private String shipCountry;

    @JsonProperty("TermsCode")
    private String termsCode;

    @JsonProperty("ShipViaCode")
    private String shipViaCode = "na";

    @JsonProperty("ReadyToPrint")
    private Boolean readyToPrint = false;

    @JsonProperty("PrintAs")
    private String printAs = "N";

    @JsonProperty("PODetails")
    private List<PoDetail> details;
}
