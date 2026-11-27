package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;

import java.util.List;

public interface VendorSvcClient {
    List<EpicorVendor> listByVendorId(String companyId, String vendorId);
    EpicorVendor getByVendId(String company, String vendorId);
}
