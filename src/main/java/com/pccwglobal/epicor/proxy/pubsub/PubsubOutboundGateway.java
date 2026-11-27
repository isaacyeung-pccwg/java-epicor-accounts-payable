package com.pccwglobal.epicor.proxy.pubsub;

import com.pccwglobal.epicor.proxy.constant.CommonConstant;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.messaging.handler.annotation.Header;

@MessagingGateway(defaultRequestChannel = CommonConstant.PUBSUB_CHANNEL_BEAN_NAME)
public interface PubsubOutboundGateway {
    void sendToPubsub(String text, @Header("MESSAGE_TYPE") String messageType, @Header("USER") String user);
}
