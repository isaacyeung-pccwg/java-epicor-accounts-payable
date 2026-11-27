package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class APInvGroupServiceImpl implements APInvGroupService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    APInvGrpSvcClient apInvGrpSvcClient;

    @Override
    public void createIfNotExist(String company, String groupId) {
        try {
            apInvGrpSvcClient.getById(company, groupId);
            return;
        } catch (NotFoundException e) {
            logger.debug("APInvGrp [{}] is not found", groupId);

            APInvGrp newApInvGrp = apInvGrpSvcClient.getNewAPInvGrp(company);
            newApInvGrp.setActiveUserID("");
            newApInvGrp.setGenLegalNumsEnabled(true);
            newApInvGrp.setGroupID(groupId);

            apInvGrpSvcClient.createNewAPInvGrp(company, newApInvGrp);
            apInvGrpSvcClient.unlockAPInvGrp(company, groupId);
        }
    }

    @Autowired
    public void setApInvGrpSvcClient(APInvGrpSvcClient apInvGrpSvcClient) {
        this.apInvGrpSvcClient = apInvGrpSvcClient;
    }
}

