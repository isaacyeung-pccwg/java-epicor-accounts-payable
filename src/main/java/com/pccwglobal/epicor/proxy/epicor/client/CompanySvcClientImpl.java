package com.pccwglobal.epicor.proxy.epicor.client;

import com.pccwglobal.epicor.proxy.vo.epicor.EpicorCompany;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class CompanySvcClientImpl extends BaseClient implements CompanySvcClient {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public EpicorCompany findCompany(String company) {
        logger.debug("findCompany, company={}", company);

        final String url = buildUrl(getProps().getUri().getGetCompany(), company);
        ResponseEntity<EpicorCompany> response =
                getRestTemplate().getForEntity(url, EpicorCompany.class);
        return response.getBody();
    }
}
