package com.pccwglobal.epicor.proxy.config;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.integration.AckMode;
import com.google.cloud.spring.pubsub.integration.inbound.PubSubInboundChannelAdapter;
import com.google.cloud.spring.pubsub.integration.outbound.PubSubMessageHandler;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.cloud.spring.pubsub.support.GcpPubSubHeaders;
import com.pccwglobal.epicor.proxy.constant.CommonConstant;
import com.pccwglobal.epicor.proxy.processor.PubsubMessageProcessorManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

@Configuration
public class PubSubConfig {

    final PubsubMessageProcessorManager pubsubMessageProcessorManager;

    @Value("${pubsubSubscrptionName}")
    String pubsubSubscriptionName;
    @Value("${pubsubTopicName}")
    String pubsubTopicName;

    Logger logger = LoggerFactory.getLogger(PubSubConfig.class);

    public PubSubConfig(PubsubMessageProcessorManager pubsubMessageProcessorManager) {
        logger.debug("creating PubSubConfig");
        this.pubsubMessageProcessorManager = pubsubMessageProcessorManager;
    }

    @Bean(CommonConstant.PUBSUB_CHANNEL_BEAN_NAME)
    public MessageChannel epicorChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = CommonConstant.PUBSUB_CHANNEL_BEAN_NAME)
    public MessageHandler messageSender(PubSubTemplate pubsubTemplate) {
        return new PubSubMessageHandler(pubsubTemplate, pubsubTopicName);
    }

    @Bean
    public PubSubInboundChannelAdapter messageChannelAdapter(
            @Qualifier(CommonConstant.PUBSUB_CHANNEL_BEAN_NAME) MessageChannel inputChannel,
            PubSubTemplate pubSubTemplate) {
        PubSubInboundChannelAdapter adapter =
                new PubSubInboundChannelAdapter(pubSubTemplate, pubsubSubscriptionName);
        adapter.setOutputChannel(inputChannel);
        adapter.setAckMode(AckMode.AUTO_ACK);

        return adapter;
    }

    @Bean
    @ServiceActivator(inputChannel = CommonConstant.PUBSUB_CHANNEL_BEAN_NAME)
    public MessageHandler messageReceiver() {
        return message -> {
            BasicAcknowledgeablePubsubMessage originalMessage =
                    message.getHeaders().get(GcpPubSubHeaders.ORIGINAL_MESSAGE, BasicAcknowledgeablePubsubMessage.class);
            pubsubMessageProcessorManager.process(originalMessage);
        };
    }
}
