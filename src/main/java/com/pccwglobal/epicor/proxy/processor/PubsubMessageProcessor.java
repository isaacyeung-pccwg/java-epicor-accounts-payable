package com.pccwglobal.epicor.proxy.processor;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;

public interface PubsubMessageProcessor {
    public boolean process(BasicAcknowledgeablePubsubMessage message);
}
