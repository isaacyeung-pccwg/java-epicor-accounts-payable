package com.pccwglobal.epicor.proxy.vo.epicor;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EpicorAPInvoiceDetail {

	@JsonProperty("Company")
	private String company;

	@JsonProperty("VendorNum")
	private Integer vendorNum;

	@JsonProperty("InvoiceNum")
	private String invoiceNum;

	@JsonProperty("InvoiceLine")
	private Integer invoiceLine;

	@JsonProperty("LineType")
	private String lineType;

	@JsonProperty("GLAccount")
	private String gLAccount;

	@JsonProperty("Description")
	private String description;

	@JsonProperty("DocScrUnitCost")
	private BigDecimal docScrUnitCost;

	@JsonProperty("ScrUnitCost")
	private BigDecimal scrUnitCost;

	@JsonProperty("UnitCost")
	private BigDecimal unitCost;

	@JsonProperty("DocUnitCost")
	private BigDecimal docUnitCost;

	@JsonProperty("DocDspLineTotal")
	private BigDecimal docDspLineTotal;

	@JsonProperty("DocGLLineTotal")
	private BigDecimal docGLLineTotal;

	@JsonProperty("DocLineExpenses")
	private BigDecimal docLineExpenses;

	@JsonProperty("DocLineSubtotal")
	private BigDecimal docLineSubtotal;

	@JsonProperty("DocLineTotal")
	private BigDecimal docLineTotal;

	@JsonProperty("DspLineTotal")
	private BigDecimal dspLineTotal;

	@JsonProperty("GLLineTotal")
	private BigDecimal gLLineTotal;

	@JsonProperty("LineExpenses")
	private BigDecimal lineExpenses;

	@JsonProperty("LineSubtotal")
	private BigDecimal lineSubtotal;

	@JsonProperty("LineTotal")
	private BigDecimal lineTotal;

	@JsonProperty("ScrExtCost")
	private BigDecimal scrExtCost;

	@JsonProperty("CurrencyCode")
	private String currencyCode;

	@JsonProperty("ScrOurQty")
	private BigDecimal scrOurQty;

	@JsonProperty("ScrVendorQty")
	private BigDecimal scrVendorQty;

	@JsonProperty("PartNum")
	private String partNum;

	@JsonProperty("VenPartNum")
	private String venPartNum;

	@JsonProperty("PUM")
	private String pUM;

	@JsonProperty("PONum")
	private Integer pONum;

	@JsonProperty("DocInTaxAmt")
	private BigDecimal docInTaxAmt;

	@JsonProperty("DocScrTotalTax")
	private BigDecimal docScrTotalTax;

	@JsonProperty("InTaxAmt")
	private BigDecimal inTaxAmt;

	@JsonProperty("TotalTax")
	private BigDecimal totalTax;

	@JsonProperty("DocTotalTax")
	private BigDecimal docTotalTax;

	@JsonProperty("ScrTotalTax")
	private BigDecimal scrTotalTax;

	@JsonProperty("TaxCatID")
	private String taxCatID;

	@JsonProperty("VendorNumVendorID")
	private String vendorNumVendorID;

	@JsonProperty("VendorQty")
	private BigDecimal vendorQty;

	@JsonProperty("OurQty")
	private BigDecimal ourQty;

	@JsonProperty("LineComment")
	private String lineComment;

	@JsonProperty("ScrDocExtCost")
	private BigDecimal scrDocExtCost;

	@JsonProperty("GroupID")
	private String groupID;

	@JsonProperty("DebitMemo")
	private Boolean debitMemo;

	@JsonProperty("Rpt1DspLineTotal")
	private BigDecimal rpt1DspLineTotal;

	@JsonProperty("Rpt1GLLineTotal")
	private BigDecimal rpt1GLLineTotal;

	@JsonProperty("Rpt1LineExpenses")
	private BigDecimal rpt1LineExpenses;

	@JsonProperty("Rpt1LineSubTotal")
	private BigDecimal rpt1LineSubTotal;

	@JsonProperty("Rpt1LineTotal")
	private BigDecimal rpt1LineTotal;

	@JsonProperty("Rpt1ScrExtCost")
	private BigDecimal rpt1ScrExtCost;

	@JsonProperty("Rpt1ScrUnitCost")
	private BigDecimal rpt1ScrUnitCost;

	@JsonProperty("Rpt1UnitCost")
	private BigDecimal rpt1UnitCost;

	@JsonProperty("RowMod")
	private String rowMod;

}
