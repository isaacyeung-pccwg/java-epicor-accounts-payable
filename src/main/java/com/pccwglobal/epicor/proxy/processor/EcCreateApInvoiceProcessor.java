package com.pccwglobal.epicor.proxy.processor;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.service.EcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EcCreateApInvoiceProcessor implements PubsubMessageProcessor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    final EcService ecService;

    public EcCreateApInvoiceProcessor(EcService ecService) {
        this.ecService = ecService;
    }

    @Override
    public boolean process(BasicAcknowledgeablePubsubMessage message) {
        PubsubMessage pubsubMessage = message.getPubsubMessage();
        String ecRefNum = pubsubMessage.getData().toStringUtf8();
        logger.debug("process create ap invoice request, ecRefNum={}", ecRefNum);
        return ecService.generateVoucher(ecRefNum);
    }
}
