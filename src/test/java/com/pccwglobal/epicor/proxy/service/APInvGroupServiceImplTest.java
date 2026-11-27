package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.epicor.client.APInvGrpSvcClient;
import com.pccwglobal.epicor.proxy.exception.NotFoundException;
import com.pccwglobal.epicor.proxy.vo.epicor.ec.apinvgrp.APInvGrp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class APInvGroupServiceImplTest {
    @Mock
    private APInvGrpSvcClient apInvGrpSvcClient;

    @InjectMocks
    private APInvGroupServiceImpl apInvGroupServiceImpl = new APInvGroupServiceImpl();

    @Test
    void createIfNotExistFound() {
        final String company = "010";
        final String groupId = "staging";
        Mockito.when(apInvGrpSvcClient.getById(eq(company), eq(groupId))).thenReturn(new APInvGrp());

        apInvGroupServiceImpl.createIfNotExist(company, "staging");
        verify(apInvGrpSvcClient).getById(eq(company), eq(groupId));
    }

    @Test
    void createIfNotExistNotFound() {
        final String company = "010";
        final String groupId = "staging";
        Mockito.when(apInvGrpSvcClient.getById(eq(company), eq(groupId))).thenThrow(NotFoundException.class);
        Mockito.when(apInvGrpSvcClient.getNewAPInvGrp(eq(company))).thenReturn(new APInvGrp());
        apInvGroupServiceImpl.createIfNotExist(company, "staging");
        verify(apInvGrpSvcClient).getById(eq(company), eq(groupId));
        verify(apInvGrpSvcClient).createNewAPInvGrp(eq(company), any(APInvGrp.class));
        verify(apInvGrpSvcClient).unlockAPInvGrp(eq(company), eq(groupId));
    }
}