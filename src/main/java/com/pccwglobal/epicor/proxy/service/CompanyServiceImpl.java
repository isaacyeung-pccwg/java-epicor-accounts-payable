package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.CompanySvcClient;
import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CompanyServiceImpl implements CompanyService {

    CompanySvcClient companySvcClient;

    @Override
    public EpicorCompany findCompany(String company) {
        return companySvcClient.findCompany(company);
    }

    @Autowired
    public void setCompanySvcClient(CompanySvcClient companySvcClient) {
        this.companySvcClient = companySvcClient;
    }
}
