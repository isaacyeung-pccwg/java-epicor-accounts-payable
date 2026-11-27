package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.GetByVendIDRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.GetByVendIDResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class VendorSvcClientImpl extends BaseClient implements VendorSvcClient {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public List<EpicorVendor> listByVendorId(String companyId, String vendorId) {
        logger.debug("listByVendorId, companyId={}, vendorId={}", companyId, vendorId);

        List<EpicorVendor> result = new ArrayList<>();

        EpicorVendor vendor = getByVendId(companyId, vendorId);
        if (vendor != null) {
            result.add(vendor);
        }

        return result;
    }

    @Override
    public EpicorVendor getByVendId(String company, String vendorId) {
        logger.debug("getByVendId, companyId={}, vendorId={}", company, vendorId);

        GetByVendIDRequest request = new GetByVendIDRequest();
        request.setVendorId(vendorId);

        final String url = buildUrl(getProps().getUri().getGetVendorByID(), company);
        return getRestTemplate().postForEntity(url, request, GetByVendIDResponse.class).getBody().getReturnObj().getVendor()[0];
    }
}
