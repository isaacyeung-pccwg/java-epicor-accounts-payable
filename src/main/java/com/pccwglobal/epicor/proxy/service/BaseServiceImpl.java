package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.epicor.client.VendorSvcClient;
import com.pccwglobal.epicor.proxy.exception.BadRequestException;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.exception.UnauthroizedException;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import com.pccwglobal.epicor.proxy.vo.epicor.vendor.EpicorVendor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class BaseServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(BaseServiceImpl.class);

    private CompanySvcClient companySvcClient;
    private VendorSvcClient vendorSvcClient;

    protected boolean epicorCompanyExists(String company) {
        try {
            EpicorCompany epicorCompany = companySvcClient.findCompany(company);
            logger.debug("found company, name = [{}]", epicorCompany.getName());
            return true;
        } catch (NotFoundException | UnauthroizedException | BadRequestException exception) {
            logger.error("failed to get company", exception);
            return false;
        }
    }

    protected Integer getVendorNum(String company, String vendorCode) {
        List<EpicorVendor> vendors = vendorSvcClient.listByVendorId(company, vendorCode);
        return vendors.isEmpty() ? null : vendors.get(0).getVendorNum();
    }

    @Autowired
    public void setCompanySvcClient(CompanySvcClient companySvcClient) {
        this.companySvcClient = companySvcClient;
    }

    @Autowired
    public void setVendorSvcClient(VendorSvcClient vendorSvcClient) {
        this.vendorSvcClient = vendorSvcClient;
    }
}
