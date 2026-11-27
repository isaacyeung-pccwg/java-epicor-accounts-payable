package com.pccwglobal.epicor.proxy.vo.epicor;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorLegalNumGenOpts {

	@JsonProperty("Company")
	private String company;

	@JsonProperty("LegalNumberID")
	private String legalNumberID;

	@JsonProperty("TransYear")
	private Integer transYear;

	@JsonProperty("TransYearSuffix")
	private String transYearSuffix;

	@JsonProperty("DspTransYear")
	private Integer dspTransYear;

	@JsonProperty("ShowDspTransYear")
	private Boolean showDspTransYear;

	@JsonProperty("Prefix")
	private String prefix;

	@JsonProperty("PrefixList")
	private String prefixList;

	@JsonProperty("NumberSuffix")
	private String numberSuffix;

	@JsonProperty("EnablePrefix")
	private Boolean enablePrefix;

	@JsonProperty("EnableSuffix")
	private Boolean enableSuffix;

	@JsonProperty("NumberOption")
	private String numberOption;

	@JsonProperty("DocumentDate")
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private Date documentDate;

	@JsonProperty("GenerationType")
	private String generationType;

	@JsonProperty("Description")
	private String description;

	@JsonProperty("TransPeriod")
	private Integer transPeriod;

	@JsonProperty("PeriodPrefix")
	private String periodPrefix;

	@JsonProperty("ShowTransPeriod")
	private Boolean showTransPeriod;

	@JsonProperty("LegalNumber")
	private String legalNumber;

	@JsonProperty("TranDocTypeID")
	private String tranDocTypeID;

	@JsonProperty("TranDocTypeID2")
	private String tranDocTypeID2;

	@JsonProperty("GenerationOption")
	private String generationOption;

	@JsonProperty("SysRowID")
	private String sysRowID;

	@JsonProperty("RowMod")
	private String rowMod;

}
