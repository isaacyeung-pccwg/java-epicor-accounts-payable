package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.StringJoiner;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoDetail {
    @JsonProperty("Company")
    private String company;

    @JsonProperty("POLine")
    private Integer line;

    @JsonProperty("ScrUnitCost")
    private BigDecimal unitCost;

    @JsonProperty("DocScrUnitCost")
    private BigDecimal docUnitCost;

    @JsonProperty("CalcOurQty")
    private BigDecimal ourQty;

    @JsonProperty("CalcVendQty")
    private BigDecimal vendorQty;

    @JsonProperty("PUM")
    private String uom = "EA";

    @JsonProperty("PartNum")
    private String partNum;

    @JsonProperty("VenPartNum")
    private String vendorPartNum;

    @JsonProperty("LineDesc")
    private String description;

    @JsonProperty("ClassID")
    private String classId = "PU";

    @JsonProperty("CurrencyCode")
    private String currencyCode;
    
    @JsonProperty("CommentText")
    private String commentText;

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public Integer getLine() {
        return line;
    }

    public void setLine(Integer line) {
        this.line = line;
    }

    public BigDecimal getDocUnitCost() {
        return docUnitCost;
    }

    public void setDocUnitCost(BigDecimal docUnitCost) {
        this.docUnitCost = docUnitCost;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getOurQty() {
        return ourQty;
    }

    public void setOurQty(BigDecimal ourQty) {
        this.ourQty = ourQty;
    }

    public BigDecimal getVendorQty() {
        return vendorQty;
    }

    public void setVendorQty(BigDecimal vendorQty) {
        this.vendorQty = vendorQty;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getPartNum() {
        return partNum;
    }

    public void setPartNum(String partNum) {
        this.partNum = partNum;
    }

    public String getVendorPartNum() {
        return vendorPartNum;
    }

    public void setVendorPartNum(String vendorPartNum) {
        this.vendorPartNum = vendorPartNum;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCommentText() {
		return commentText;
	}

	public void setCommentText(String commentText) {
		this.commentText = commentText;
	}

	@Override
    public String toString() {
        return new StringJoiner(", ", PoDetail.class.getSimpleName() + "[", "]")
                .add("company='" + company + "'")
                .add("line=" + line)
                .add("unitCost=" + unitCost)
                .add("docUnitCost=" + docUnitCost)
                .add("ourQty=" + ourQty)
                .add("vendorQty=" + vendorQty)
                .add("uom='" + uom + "'")
                .add("partNum='" + partNum + "'")
                .add("vendorPartNum='" + vendorPartNum + "'")
                .add("description='" + description + "'")
                .add("classId='" + classId + "'")
                .add("currencyCode='" + currencyCode + "'")
                .add("commentText='" + commentText + "'")
                .toString();
    }
}
