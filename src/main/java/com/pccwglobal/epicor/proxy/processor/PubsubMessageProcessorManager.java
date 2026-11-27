package com.pccwglobal.epicor.proxy.processor;

import com.google.auto.value.AutoOneOf;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.pccwglobal.epicor.proxy.constant.CacheName;
import com.pccwglobal.epicor.proxy.constant.MessageType;
import com.pccwglobal.epicor.proxy.constant.PubSubAttrName;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PubsubMessageProcessorManager {

    Logger logger = LoggerFactory.getLogger(PubsubMessageProcessorManager.class);
    CreatePoProcessor createPoProcessor;
    IsHandshakeProcessor isHandshakeProcessor;
    EcCreateApInvoiceProcessor ecCreateApInvoiceProcessor;
    CreateBrPoProcessor createBrPoProcessor;
    CreateCtPoProcessor createCtPoProcessor;
    PostCreatePrProcessor postCreatePrProcessor;
    ProcessScnProcessor processScnProcessor;
    UnlockGroupProcessor unlockGroupProcessor;
    ImportInvoiceProcessor importInvoiceProcessor;
    CacheManager cacheManager;

    public void process(BasicAcknowledgeablePubsubMessage message) {
        logger.debug("handling message {}", message.getPubsubMessage().getPublishTime());
        Map<String, String> attrMap = message.getPubsubMessage().getAttributesMap();
        String msgType = attrMap.get(PubSubAttrName.MESSAGE_TYPE.name());
        boolean result = false;

        if (StringUtils.isNotBlank(msgType)) {
            logger.debug("process message, message type = {}", msgType);
            if (!isMessageBusy(message)) {
                logger.debug("message is not yet handled");
                PubsubMessageProcessor processor = getProcessor(msgType);
                if (processor != null) {
                    try {
                        markMessageProcessing(message);
                        result = processor.process(message);
                    } catch (Exception e) {
                        logger.error("failed to process message", e);
                    } finally {
                        if (result) {
                            logger.debug("mark message processed");
                            markMessageProcessed(message);
                            message.ack();
                        } else {
                            markMessageFailed(message);
                            message.ack();
                        }
                    }
                } else {
                    logger.debug("unknown message");
                    message.ack();
                }
            } else {
                logger.debug("duplicated message");
                message.ack();
            }
        }
    }

    public PubsubMessageProcessor getProcessor(String msgType) {
        if (StringUtils.equals(msgType, MessageType.CREATE_PO)) {
            return createPoProcessor;
        } else if (StringUtils.equals(msgType, MessageType.CREATE_EC_APINV)) {
           return ecCreateApInvoiceProcessor;
        } else if (StringUtils.equals(msgType, MessageType.IS_HANDSHAKE)) {
            return isHandshakeProcessor;
        } else if (StringUtils.equals(msgType, MessageType.CREATE_PO_BR)) {
            return createBrPoProcessor;
        } else if (StringUtils.equals(msgType, MessageType.CREATE_PO_CT)) {
            return createCtPoProcessor;
        } else if (StringUtils.equals(msgType, MessageType.POST_CREATE_PR)) {
            return postCreatePrProcessor;
        }
		else if (StringUtils.equals(msgType, MessageType.PROCESS_SCN))
			return processScnProcessor;
		else if (StringUtils.equals(msgType, MessageType.UNLOCK_GROUP))
			return unlockGroupProcessor;
		else if (StringUtils.equals(msgType, MessageType.IMPORT_INVOICE))
			return importInvoiceProcessor;
        return null;
    }

    private boolean isMessageBusy(BasicAcknowledgeablePubsubMessage originalMessage) {
        String cacheValue = getCache().get(originalMessage.getPubsubMessage().getMessageId(), String.class);
//        logger.debug("message id: {}", cacheValue);
        return StringUtils.equalsAny(cacheValue, "PROCESSED", "PROCESSING", "FAILED");
    }

    private void markMessageProcessing(BasicAcknowledgeablePubsubMessage originalMessage) {
        getCache().putIfAbsent(originalMessage.getPubsubMessage().getMessageId(), "PROCESSING");
    }

    private void markMessageProcessed(BasicAcknowledgeablePubsubMessage originalMessage) {
        getCache().putIfAbsent(originalMessage.getPubsubMessage().getMessageId(), "PROCESSED");
    }

    private void markMessageFailed(BasicAcknowledgeablePubsubMessage originalMessage) {
        getCache().putIfAbsent(originalMessage.getPubsubMessage().getMessageId(), "FAILED");
    }

    private Cache getCache() {
        return cacheManager.getCache(CacheName.PROCESSED_MESSAGE_ID.name());
    }

    @Autowired
    public void setCreatePoProcessor(CreatePoProcessor createPoProcessor) {
        this.createPoProcessor = createPoProcessor;
    }

    @Autowired
    public void setIsHandshakeProcessor(IsHandshakeProcessor isHandshakeProcessor) {
        this.isHandshakeProcessor = isHandshakeProcessor;
    }

    @Autowired
    public void setEcCreateApInvoiceProcessor(EcCreateApInvoiceProcessor ecCreateApInvoiceProcessor) {
        this.ecCreateApInvoiceProcessor = ecCreateApInvoiceProcessor;
    }

    @Autowired
    public void setCreateBrPoProcessor(CreateBrPoProcessor createBrPoProcessor) {
        this.createBrPoProcessor = createBrPoProcessor;
    }

    @Autowired
    public void setCreateCtPoProcessor(CreateCtPoProcessor createCtPoProcessor) {
        this.createCtPoProcessor = createCtPoProcessor;
    }

    @Autowired
    public void setPostCreatePrProcessor(PostCreatePrProcessor postCreatePrProcessor) {
        this.postCreatePrProcessor = postCreatePrProcessor;
    }

	@Autowired
	public void setProcessScnProcessor(ProcessScnProcessor processScnProcessor) {
		this.processScnProcessor = processScnProcessor;
	}

	@Autowired
	public void setUnlockGroupProcessor(UnlockGroupProcessor unlockGroupProcessor) {
		this.unlockGroupProcessor = unlockGroupProcessor;
	}

	@Autowired
	public void setImportInvoiceProcessor(ImportInvoiceProcessor importInvoiceProcessor) {
		this.importInvoiceProcessor = importInvoiceProcessor;
	}

    @Autowired
    public void setCacheManager(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }
}
