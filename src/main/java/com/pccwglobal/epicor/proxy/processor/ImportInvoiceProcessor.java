package com.pccwglobal.epicor.proxy.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.service.IsService;

@Component
public class ImportInvoiceProcessor implements PubsubMessageProcessor {

	Logger logger = LoggerFactory.getLogger(ImportInvoiceProcessor.class);
	IsService isService;

	public ImportInvoiceProcessor(IsService isService) {
		this.isService = isService;
	}

	@Override
	public boolean process(BasicAcknowledgeablePubsubMessage message) {
		PubsubMessage pubsubMessage = message.getPubsubMessage();
		String identifier = pubsubMessage.getData().toStringUtf8();
		logger.debug("process Import Invoice request, identifier={}", identifier);
		isService.importInvoice(identifier);
		return true;
	}

}
