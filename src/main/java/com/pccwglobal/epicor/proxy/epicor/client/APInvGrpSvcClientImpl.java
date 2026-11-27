package com.pccwglobal.epicor.proxy.epicor.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrp;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrpSvcListResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.GetByIDResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.GetNewAPInvGrpNoLockDs;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.GetNewAPInvGrpNoLockRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.GetNewAPInvGrpNoLockResponse;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.UnlockGroupRequest;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.UnlockGroupResponse;

@Component
public class APInvGrpSvcClientImpl extends BaseClient implements APInvGrpSvcClient {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public UnlockGroupResponse unlockGroup(String company, UnlockGroupRequest request) {
		logger.debug("unlockGroup, company={}, request={}", company, request);
		final String url = buildUrl(getProps().getUri().getUnlockGroup(), company);
		ResponseEntity<UnlockGroupResponse> response =
				getRestTemplate().postForEntity(url, request, UnlockGroupResponse.class);
		return response.getBody();
    }

	@Override
	public APInvGrpSvcListResponse apInvGrpSvcList(String company) {
		logger.debug("apInvGrpSvcList, company={}", company);
		final String url = buildUrl(getProps().getUri().getApInvGrpSvcList(), company);
		ResponseEntity<APInvGrpSvcListResponse> response =
				getRestTemplate().getForEntity(url, APInvGrpSvcListResponse.class);
		return response.getBody();
	}

    @Override
    public APInvGrp getById(String company, String groupId) {
        logger.debug("getById, company={}, groupId={}", company, groupId);
        ResponseEntity<GetByIDResponse> response =
                getRestTemplate().getForEntity(
                        getUriComponentsBuilder(getProps().getUri().getApInvGrpSvcGetByID())
                            .queryParam("groupID", groupId)
                            .build(company), GetByIDResponse.class);
        return response.getBody().getReturnObj().getApInvGrps()[0];
    }

    @Override
    public APInvGrp getNewAPInvGrp(String company) {
        logger.debug("getNewAPInvGrp, company={}");

        final String url = buildUrl(getProps().getUri().getApInvGrpSvcGetNewAPInv(), company);

        GetNewAPInvGrpNoLockRequest request = new GetNewAPInvGrpNoLockRequest();
        request.setDs(new GetNewAPInvGrpNoLockDs());

        ResponseEntity<GetNewAPInvGrpNoLockResponse> response =
                getRestTemplate().postForEntity(url, request, GetNewAPInvGrpNoLockResponse.class);

        return response.getBody().getParameters().getDs().getApInvGrps()[0];
    }

    @Override
    public void createNewAPInvGrp(String company, APInvGrp apInvGrp) {
        logger.debug("createNewAPInvGrp, company={}");

        final String url = buildUrl(getProps().getUri().getApInvGrpSvcCreateNewAPInv(), company);
        getRestTemplate().postForEntity(url, apInvGrp, Void.class);
    }

    @Override
    public void unlockAPInvGrp(String company, String groupID) {
        logger.debug("createNewAPInvGrp, company={}");
        UnlockGroupRequest request = new UnlockGroupRequest();
        request.setInGroupID(groupID);

        final String url = buildUrl(getProps().getUri().getApInvGrpSvcUnlockGroup(), company);
        getRestTemplate().postForEntity(url, request, Void.class);
    }
}
