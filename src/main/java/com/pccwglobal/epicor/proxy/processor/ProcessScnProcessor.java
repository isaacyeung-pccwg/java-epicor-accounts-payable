package com.pccwglobal.epicor.proxy.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.service.SupCntNovService;

@Component
public class ProcessScnProcessor implements PubsubMessageProcessor {

	Logger logger = LoggerFactory.getLogger(ProcessScnProcessor.class);
	final SupCntNovService scnService;

	public ProcessScnProcessor(SupCntNovService scnService) {
		this.scnService = scnService;
	}

	@Override
	public boolean process(BasicAcknowledgeablePubsubMessage message) {
		PubsubMessage pubsubMessage = message.getPubsubMessage();
		String identifier = pubsubMessage.getData().toStringUtf8();
		logger.debug("process Supplier Contract Novation request, identifier={}", identifier);
		scnService.process(identifier);
		return true;
	}

}
