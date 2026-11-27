package com.pccwglobal.epicor.proxy.vo.epicor.vendor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;

import java.util.List;

public class EpicorVendorResponse {
    @JsonProperty("value")
    private List<EpicorVendor> returnObj;
}
