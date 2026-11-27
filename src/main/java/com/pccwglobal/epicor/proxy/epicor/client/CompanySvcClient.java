package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;

public interface CompanySvcClient {
    EpicorCompany findCompany(String company);
}
