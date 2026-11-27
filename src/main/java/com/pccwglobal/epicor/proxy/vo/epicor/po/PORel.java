package com.pccwglobal.epicor.proxy.vo.epicor.po;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PORel {
    @JsonProperty("Company")
    private String company;
    @JsonProperty("OpenRelease")
    private Boolean openRelease;
    @JsonProperty("VoidRelease")
    private Boolean voidRelease;
    @JsonProperty("PONum")
    private Integer pONum;
    @JsonProperty("POLine")
    private Integer pOLine;
    @JsonProperty("PORelNum")
    private Integer pORelNum;
    @JsonProperty("DueDate")
    private String dueDate;
    @JsonProperty("XRelQty")
    private Double xRelQty;
    @JsonProperty("PurchasingFactor")
    private Double purchasingFactor;
    @JsonProperty("RelQty")
    private Double relQty;
    @JsonProperty("JobNum")
    private String jobNum;
    @JsonProperty("AssemblySeq")
    private Integer assemblySeq;
    @JsonProperty("JobSeqType")
    private String jobSeqType;
    @JsonProperty("JobSeq")
    private Integer jobSeq;
    @JsonProperty("WarehouseCode")
    private String warehouseCode;
    @JsonProperty("ReceivedQty")
    private Double receivedQty;
    @JsonProperty("ExpOverride")
    private Boolean expOverride;
    @JsonProperty("ReqNum")
    private Integer reqNum;
    @JsonProperty("ReqLine")
    private Integer reqLine;
    @JsonProperty("Plant")
    private String plant;
    @JsonProperty("PromiseDt")
    private Object promiseDt;
    @JsonProperty("ProjectID")
    private String projectID;
    @JsonProperty("Confirmed")
    private Boolean confirmed;
    @JsonProperty("ConfirmVia")
    private String confirmVia;
    @JsonProperty("ReqChgDate")
    private Object reqChgDate;
    @JsonProperty("ReqChgQty")
    private Double reqChgQty;
    @JsonProperty("LockRel")
    private String lockRel;
    @JsonProperty("RefDisplayAccount")
    private String refDisplayAccount;
    @JsonProperty("RefType")
    private String refType;
    @JsonProperty("RefCode")
    private String refCode;
    @JsonProperty("RefCodeDesc")
    private String refCodeDesc;
    @JsonProperty("OrderNum")
    private Integer orderNum;
    @JsonProperty("OrderLine")
    private Integer orderLine;
    @JsonProperty("OrderRelNum")
    private Integer orderRelNum;
    @JsonProperty("Linked")
    private Boolean linked;
    @JsonProperty("ExtCompany")
    private String extCompany;
    @JsonProperty("ShippedQty")
    private Double shippedQty;
    @JsonProperty("TranType")
    private String tranType;
    @JsonProperty("GlbCompany")
    private String glbCompany;
    @JsonProperty("GlbPlant")
    private String glbPlant;
    @JsonProperty("GlbWarehouse")
    private String glbWarehouse;
    @JsonProperty("GlbCreateJobMtl")
    private Boolean glbCreateJobMtl;
    @JsonProperty("ShippedDate")
    private Object shippedDate;
    @JsonProperty("ContainerID")
    private Integer containerID;
    @JsonProperty("PurchasingFactorDirection")
    private String purchasingFactorDirection;
    @JsonProperty("PreviousDueDate")
    private Object previousDueDate;
    @JsonProperty("BaseQty")
    private Double baseQty;
    @JsonProperty("BaseUOM")
    private String baseUOM;
    @JsonProperty("BTOOrderNum")
    private Integer bTOOrderNum;
    @JsonProperty("BTOOrderLine")
    private Integer bTOOrderLine;
    @JsonProperty("BTOOrderRelNum")
    private Integer bTOOrderRelNum;
    @JsonProperty("DropShip")
    private Boolean dropShip;
    @JsonProperty("ShipToNum")
    private String shipToNum;
    @JsonProperty("SoldToNum")
    private Integer soldToNum;
    @JsonProperty("SMIRcvdQty")
    private Double sMIRcvdQty;
    @JsonProperty("ShpConNum")
    private Integer shpConNum;
    @JsonProperty("ShipToCustNum")
    private Integer shipToCustNum;
    @JsonProperty("MangCustNum")
    private Integer mangCustNum;
    @JsonProperty("UseOTS")
    private Boolean useOTS;
    @JsonProperty("OTSName")
    private String oTSName;
    @JsonProperty("OTSAddress1")
    private String oTSAddress1;
    @JsonProperty("OTSAddress2")
    private String oTSAddress2;
    @JsonProperty("OTSAddress3")
    private String oTSAddress3;
    @JsonProperty("OTSCity")
    private String oTSCity;
    @JsonProperty("OTSState")
    private String oTSState;
    @JsonProperty("OTSZIP")
    private String otszip;
    @JsonProperty("OTSResaleID")
    private String oTSResaleID;
    @JsonProperty("OTSContact")
    private String oTSContact;
    @JsonProperty("OTSFaxNum")
    private String oTSFaxNum;
    @JsonProperty("OTSPhoneNum")
    private String oTSPhoneNum;
    @JsonProperty("OTSCountryNum")
    private Integer oTSCountryNum;
    @JsonProperty("ComplianceMsg")
    private String complianceMsg;
    @JsonProperty("PORelOpen")
    private Boolean pORelOpen;
    @JsonProperty("Mapping")
    private Boolean mapping;
    @JsonProperty("PhaseID")
    private String phaseID;
    @JsonProperty("WBSPhaseID")
    private String wBSPhaseID;
    @JsonProperty("IsMultiRel")
    private Boolean isMultiRel;
    @JsonProperty("SysRevID")
    private Integer sysRevID;
    @JsonProperty("SysRowID")
    private String sysRowID;
    @JsonProperty("SMIRemQty")
    private Double sMIRemQty;
    @JsonProperty("LockQty")
    private Boolean lockQty;
    @JsonProperty("LockDate")
    private Boolean lockDate;
    @JsonProperty("DueDateChanged")
    private Boolean dueDateChanged;
    @JsonProperty("ContractID")
    private String contractID;
    @JsonProperty("LinkToContract")
    private Boolean linkToContract;
    @JsonProperty("Status")
    private String status;
    @JsonProperty("ArrivedQty")
    private Double arrivedQty;
    @JsonProperty("InvoicedQty")
    private Double invoicedQty;
    @JsonProperty("NeedByDate")
    private Object needByDate;
    @JsonProperty("LockNeedByDate")
    private Boolean lockNeedByDate;
    @JsonProperty("InspectionQty")
    private Double inspectionQty;
    @JsonProperty("FailedQty")
    private Double failedQty;
    @JsonProperty("PassedQty")
    private Double passedQty;
    @JsonProperty("ProjProcessed")
    private Boolean projProcessed;
    @JsonProperty("DeliverTo")
    private String deliverTo;
    @JsonProperty("Taxable")
    private Boolean taxable;
    @JsonProperty("TaxExempt")
    private String taxExempt;
    @JsonProperty("NoTaxRecalc")
    private Boolean noTaxRecalc;
    @JsonProperty("EpicorFSA")
    private Boolean epicorFSA;
    @JsonProperty("ReqChgPromiseDate")
    private Object reqChgPromiseDate;
    @JsonProperty("OTSEMailAddress")
    private String oTSEMailAddress;
    @JsonProperty("AttributeSetID")
    private Integer attributeSetID;
    @JsonProperty("NumberOfPieces")
    private Integer numberOfPieces;
    @JsonProperty("NumberOfPiecesUOM")
    private String numberOfPiecesUOM;
    @JsonProperty("PlanningNumberOfPieces")
    private Integer planningNumberOfPieces;
    @JsonProperty("FirmRelease")
    private Boolean firmRelease;
    @JsonProperty("ConsolidatedPO")
    private Boolean consolidatedPO;
    @JsonProperty("ContractOrder")
    private Boolean contractOrder;
    @JsonProperty("DelPoSug")
    private Boolean delPoSug;
    @JsonProperty("DispGLAcct")
    private String dispGLAcct;
    @JsonProperty("DocTotalDedTax")
    private Integer docTotalDedTax;
    @JsonProperty("DocTotalSATax")
    private Integer docTotalSATax;
    @JsonProperty("DocTotalTax")
    private Integer docTotalTax;
    @JsonProperty("EnableBTOOrderNum")
    private Boolean enableBTOOrderNum;
    @JsonProperty("EnableGLAcct")
    private Boolean enableGLAcct;
    @JsonProperty("EstUnitCost")
    private Double estUnitCost;
    @JsonProperty("ExpDesc")
    private String expDesc;
    @JsonProperty("FromPOSugChg")
    private Boolean fromPOSugChg;
    @JsonProperty("GlbPlantName")
    private String glbPlantName;
    @JsonProperty("GlbWhseName")
    private String glbWhseName;
    @JsonProperty("Inspection")
    private Boolean inspection;
    @JsonProperty("IUM")
    private String ium;
    @JsonProperty("Lock")
    private Boolean lock;
    @JsonProperty("MangCustID")
    private String mangCustID;
    @JsonProperty("MangCustName")
    private String mangCustName;
    @JsonProperty("NotCompliant")
    private Boolean notCompliant;
    @JsonProperty("OrderHeld")
    private Boolean orderHeld;
    @JsonProperty("POHeaderApprove")
    private Boolean pOHeaderApprove;
    @JsonProperty("POType")
    private String pOType;
    @JsonProperty("PUM")
    private String pum;
    @JsonProperty("PurPoint")
    private String purPoint;
    @JsonProperty("RefCodeStatus")
    private String refCodeStatus;
    @JsonProperty("Rpt1TotalDedTax")
    private Integer rpt1TotalDedTax;
    @JsonProperty("Rpt1TotalSATax")
    private Integer rpt1TotalSATax;
    @JsonProperty("Rpt1TotalTax")
    private Integer rpt1TotalTax;
    @JsonProperty("Rpt2TotalDedTax")
    private Integer rpt2TotalDedTax;
    @JsonProperty("Rpt2TotalSATax")
    private Integer rpt2TotalSATax;
    @JsonProperty("Rpt2TotalTax")
    private Integer rpt2TotalTax;
    @JsonProperty("Rpt3TotalDedTax")
    private Integer rpt3TotalDedTax;
    @JsonProperty("Rpt3TotalSATax")
    private Integer rpt3TotalSATax;
    @JsonProperty("Rpt3TotalTax")
    private Integer rpt3TotalTax;
    @JsonProperty("ShipToAddressList")
    private String shipToAddressList;
    @JsonProperty("StatusDescription")
    private String statusDescription;
    @JsonProperty("TotalDedTax")
    private Integer totalDedTax;
    @JsonProperty("TotalSATax")
    private Integer totalSATax;
    @JsonProperty("TotalTax")
    private Integer totalTax;
    @JsonProperty("TranTypeDesc")
    private String tranTypeDesc;
    @JsonProperty("UseGlbFields")
    private Boolean useGlbFields;
    @JsonProperty("VendorID")
    private String vendorID;
    @JsonProperty("VendorName")
    private String vendorName;
    @JsonProperty("ContainerShipped")
    private Boolean containerShipped;
    @JsonProperty("ShipToAddrFormatted")
    private String shipToAddrFormatted;
    @JsonProperty("AttrClassID")
    private String attrClassID;
    @JsonProperty("TrackInventoryAttributes")
    private Boolean trackInventoryAttributes;
    @JsonProperty("EnableDynAttrButton")
    private Boolean enableDynAttrButton;
    @JsonProperty("AttributeQtyMismatch")
    private Boolean attributeQtyMismatch;
    @JsonProperty("JobMtlSeq")
    private Integer jobMtlSeq;
    @JsonProperty("JobOprSeq")
    private Integer jobOprSeq;
    @JsonProperty("BitFlag")
    private Integer bitFlag;
    @JsonProperty("AssemblySeqDescription")
    private String assemblySeqDescription;
    @JsonProperty("ContainerHeaderPromiseDate")
    private Object containerHeaderPromiseDate;
    @JsonProperty("ContainerHeaderDueDate")
    private Object containerHeaderDueDate;
    @JsonProperty("DynAttrValueSetShortDescription")
    private String dynAttrValueSetShortDescription;
    @JsonProperty("DynAttrValueSetDescription")
    private String dynAttrValueSetDescription;
    @JsonProperty("PlantName")
    private String plantName;
    @JsonProperty("POLineLineDesc")
    private String pOLineLineDesc;
    @JsonProperty("POLineVenPartNum")
    private String pOLineVenPartNum;
    @JsonProperty("POLinePartNum")
    private String pOLinePartNum;
    @JsonProperty("PONumShipName")
    private String pONumShipName;
    @JsonProperty("PONumShipToConName")
    private String pONumShipToConName;
    @JsonProperty("ProjectIDDescription")
    private String projectIDDescription;
    @JsonProperty("ReqLineLineDesc")
    private String reqLineLineDesc;
    @JsonProperty("ReqNumShipName")
    private String reqNumShipName;
    @JsonProperty("ReqNumShipToConName")
    private String reqNumShipToConName;
    @JsonProperty("ShipToCustNumBTName")
    private String shipToCustNumBTName;
    @JsonProperty("ShipToCustNumCustID")
    private String shipToCustNumCustID;
    @JsonProperty("ShipToCustNumName")
    private String shipToCustNumName;
    @JsonProperty("SoldToNumCustID")
    private String soldToNumCustID;
    @JsonProperty("SoldToNumBTName")
    private String soldToNumBTName;
    @JsonProperty("SoldToNumName")
    private String soldToNumName;
    @JsonProperty("WarehouseCodeDescription")
    private String warehouseCodeDescription;
    @JsonProperty("WBSPhaseDescription")
    private String wBSPhaseDescription;
    @JsonProperty("RowMod")
    private String rowMod;
}
