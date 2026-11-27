package com.pccwglobal.epicor.proxy.processor;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.constant.PubSubAttrName;
import com.pccwglobal.epicor.proxy.service.PoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CreatePoProcessor implements PubsubMessageProcessor {

    Logger logger = LoggerFactory.getLogger(PubsubMessageProcessorManager.class);
    final PoService poService;

    public CreatePoProcessor(PoService poService) {
        this.poService = poService;
    }

    @Override
    public boolean process(BasicAcknowledgeablePubsubMessage message) {
        PubsubMessage pubsubMessage = message.getPubsubMessage();
        Map<String, String> attrMap = pubsubMessage.getAttributesMap();
        String data = pubsubMessage.getData().toStringUtf8();
        try {
            Integer prId = Integer.parseInt(data);
            String user = attrMap.get(PubSubAttrName.USER.name());
            logger.debug("process create po request, prId={}, user={}", prId, user);
            return poService.createPo(prId, user);
        } catch (NumberFormatException e) {
            logger.info("discarding corrupted message, data={}", data);
            return true;
        }

    }
}
