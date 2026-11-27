package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.common.EmailRequest;
import com.pccwglobal.epicor.proxy.vo.common.Recipient;

import java.util.List;

public interface EmailService {
    void sendEmail(EmailRequest emailRequest);

    void sendPoGeneratedEmail(List<Recipient> recipients, String poNum, Integer prId);

}
