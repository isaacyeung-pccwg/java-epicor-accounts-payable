package com.pccwglobal.epicor.proxy.processor;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.service.IsService;

@Component
public class IsHandshakeProcessor implements PubsubMessageProcessor {

	Logger logger = LoggerFactory.getLogger(IsHandshakeProcessor.class);
	final IsService isService;

	public IsHandshakeProcessor(IsService isService) {
		this.isService = isService;
	}

	@Override
	public boolean process(BasicAcknowledgeablePubsubMessage message) {
		PubsubMessage pubsubMessage = message.getPubsubMessage();
		String isid = pubsubMessage.getData().toStringUtf8();
		logger.debug("process IS handshake request, isId={}", isid);
		return isService.handshake(isid);
	}

}
