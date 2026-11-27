package com.pccwglobal.epicor.proxy.processor;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.service.PrService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PostCreatePrProcessor implements PubsubMessageProcessor {
    Logger logger = LoggerFactory.getLogger(PostCreatePrProcessor.class);
    final PrService prService;

    public PostCreatePrProcessor(PrService prService) {
        this.prService = prService;
    }

    // probably only for service order
    @Override
    public boolean process(BasicAcknowledgeablePubsubMessage message) {
        PubsubMessage pubsubMessage = message.getPubsubMessage();
        String prId = pubsubMessage.getData().toStringUtf8();
        logger.debug("post create PR, prId={}", prId);
        if (StringUtils.isNumeric(prId)) {
            try {
                prService.postCreatePr(Integer.parseInt(prId));
            } catch (Exception e) {
                logger.error("failed to post create PR", e);
            }
        }
        return true;
    }

}
