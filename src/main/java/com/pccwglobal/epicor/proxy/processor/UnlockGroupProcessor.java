package com.pccwglobal.epicor.proxy.processor;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.constant.PubSubAttrName;
import com.pccwglobal.epicor.proxy.service.IsService;

@Component
public class UnlockGroupProcessor implements PubsubMessageProcessor {

	Logger logger = LoggerFactory.getLogger(UnlockGroupProcessor.class);
	final IsService isService;

	public UnlockGroupProcessor(IsService isService) {
		this.isService = isService;
	}

	@Override
	public boolean process(BasicAcknowledgeablePubsubMessage message) {
		PubsubMessage pubsubMessage = message.getPubsubMessage();
		Map<String, String> attrMap = pubsubMessage.getAttributesMap();
		String companyId = attrMap.get(PubSubAttrName.COMPANY_ID.name());
		String groupId = pubsubMessage.getData().toStringUtf8();
		logger.debug("process unlock group request, companyId={}, groupId={}", companyId, groupId);
		return isService.unlockGroup(companyId, groupId);
	}

}
