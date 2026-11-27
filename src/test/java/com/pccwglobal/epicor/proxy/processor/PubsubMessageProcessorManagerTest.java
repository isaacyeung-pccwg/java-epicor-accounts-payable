package com.pccwglobal.epicor.proxy.processor;

import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.google.protobuf.ByteString;
import com.google.protobuf.Timestamp;
import com.google.pubsub.v1.PubsubMessage;
import com.pccwglobal.epicor.proxy.constant.MessageType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PubsubMessageProcessorManagerTest {
    @Mock
    CreatePoProcessor createPoProcessor;
    @Mock
    IsHandshakeProcessor isHandshakeProcessor;
    @Mock
    EcCreateApInvoiceProcessor ecCreateApInvoiceProcessor;
    @Mock
    CacheManager cacheManager;
    @InjectMocks
    PubsubMessageProcessorManager pubsubMessageProcessorManager = new PubsubMessageProcessorManager();

    @Test
    void processCreatePo() {
        String messageId = "1234";
        Cache messageCache = mock(Cache.class);
        when(cacheManager.getCache(anyString())).thenReturn(messageCache);
        when(messageCache.get(eq(messageId), eq(String.class))).thenReturn(null); //not cached
        PubsubMessage pubsubMessage =
                PubsubMessage
                        .newBuilder()
                        .setMessageId(messageId)
                        .setPublishTime(Timestamp.newBuilder().build())
                        .setData(ByteString.copyFrom("PR1234".getBytes()))
                        .putAttributes("MESSAGE_TYPE", MessageType.CREATE_PO)
                        .putAttributes("USER", "user1")
                        .build();
        BasicAcknowledgeablePubsubMessage basicAcknowledgeablePubsubMessage = mock(BasicAcknowledgeablePubsubMessage.class);
        when(basicAcknowledgeablePubsubMessage.getPubsubMessage()).thenReturn(pubsubMessage);
        when(createPoProcessor.process(eq(basicAcknowledgeablePubsubMessage))).thenReturn(true);
        pubsubMessageProcessorManager.process(basicAcknowledgeablePubsubMessage);
        verify(createPoProcessor, times(1)).process(eq(basicAcknowledgeablePubsubMessage));
    }

    @Test
    void processEcCreateAPInvoice() {
        String messageId = "1234";
        Cache messageCache = mock(Cache.class);
        when(cacheManager.getCache(anyString())).thenReturn(messageCache);
        when(messageCache.get(eq(messageId), eq(String.class))).thenReturn(null); //not cached
        PubsubMessage pubsubMessage =
                PubsubMessage
                        .newBuilder()
                        .setMessageId(messageId)
                        .setPublishTime(Timestamp.newBuilder().build())
                        .setData(ByteString.copyFrom("EC1234".getBytes()))
                        .putAttributes("MESSAGE_TYPE", MessageType.CREATE_EC_APINV)
                        .putAttributes("USER", "user1")
                        .build();
        BasicAcknowledgeablePubsubMessage basicAcknowledgeablePubsubMessage = mock(BasicAcknowledgeablePubsubMessage.class);
        when(basicAcknowledgeablePubsubMessage.getPubsubMessage()).thenReturn(pubsubMessage);
        when(ecCreateApInvoiceProcessor.process(eq(basicAcknowledgeablePubsubMessage))).thenReturn(true);
        pubsubMessageProcessorManager.process(basicAcknowledgeablePubsubMessage);
        verify(ecCreateApInvoiceProcessor, times(1)).process(eq(basicAcknowledgeablePubsubMessage));
    }

    @Test
    void processIsHandshake() {
        String messageId = "1234";
        Cache messageCache = mock(Cache.class);
        when(cacheManager.getCache(anyString())).thenReturn(messageCache);
        when(messageCache.get(eq(messageId), eq(String.class))).thenReturn(null); //not cached
        PubsubMessage pubsubMessage =
                PubsubMessage
                        .newBuilder()
                        .setMessageId(messageId)
                        .setPublishTime(Timestamp.newBuilder().build())
                        .setData(ByteString.copyFrom("IS1234".getBytes()))
                        .putAttributes("MESSAGE_TYPE", MessageType.IS_HANDSHAKE)
                        .putAttributes("USER", "user1")
                        .build();
        BasicAcknowledgeablePubsubMessage basicAcknowledgeablePubsubMessage = mock(BasicAcknowledgeablePubsubMessage.class);
        when(basicAcknowledgeablePubsubMessage.getPubsubMessage()).thenReturn(pubsubMessage);
        when(isHandshakeProcessor.process(eq(basicAcknowledgeablePubsubMessage))).thenReturn(true);
        pubsubMessageProcessorManager.process(basicAcknowledgeablePubsubMessage);
        verify(isHandshakeProcessor, times(1)).process(eq(basicAcknowledgeablePubsubMessage));
    }

    @Test
    void processUnknownMessage() {
        String messageId = "1234";
        Cache messageCache = mock(Cache.class);
        when(cacheManager.getCache(anyString())).thenReturn(messageCache);
        when(messageCache.get(eq(messageId), eq(String.class))).thenReturn(null); //not cached
        PubsubMessage pubsubMessage =
                PubsubMessage
                        .newBuilder()
                        .setMessageId(messageId)
                        .setPublishTime(Timestamp.newBuilder().build())
                        .setData(ByteString.copyFrom("PR1234".getBytes()))
                        .putAttributes("MESSAGE_TYPE", "UNKNOWN")
                        .putAttributes("USER", "user1")
                        .build();
        BasicAcknowledgeablePubsubMessage basicAcknowledgeablePubsubMessage = mock(BasicAcknowledgeablePubsubMessage.class);
        when(basicAcknowledgeablePubsubMessage.getPubsubMessage()).thenReturn(pubsubMessage);

        pubsubMessageProcessorManager.process(basicAcknowledgeablePubsubMessage);
        verify(createPoProcessor, times(0)).process(eq(basicAcknowledgeablePubsubMessage));
    }

    @Test
    void processMessageAlreadyProcessing() {
        String messageId = "1234";
        Cache messageCache = mock(Cache.class);
        when(cacheManager.getCache(anyString())).thenReturn(messageCache);
        when(messageCache.get(eq(messageId), eq(String.class))).thenReturn("PROCESSING");
        PubsubMessage pubsubMessage =
                PubsubMessage
                        .newBuilder()
                        .setMessageId(messageId)
                        .setPublishTime(Timestamp.newBuilder().build())
                        .setData(ByteString.copyFrom("PR1234".getBytes()))
                        .putAttributes("MESSAGE_TYPE", MessageType.CREATE_PO)
                        .putAttributes("USER", "user1")
                        .build();
        BasicAcknowledgeablePubsubMessage basicAcknowledgeablePubsubMessage = mock(BasicAcknowledgeablePubsubMessage.class);
        when(basicAcknowledgeablePubsubMessage.getPubsubMessage()).thenReturn(pubsubMessage);

        pubsubMessageProcessorManager.process(basicAcknowledgeablePubsubMessage);
        verify(createPoProcessor, times(0)).process(eq(basicAcknowledgeablePubsubMessage));
    }

    @Test
    void getProcessor() {
        PubsubMessageProcessor pubsubMessageProcessor1 =
                pubsubMessageProcessorManager.getProcessor(MessageType.CREATE_PO);
        assertEquals(createPoProcessor, pubsubMessageProcessor1);
        PubsubMessageProcessor pubsubMessageProcessor2 =
                pubsubMessageProcessorManager.getProcessor(MessageType.CREATE_EC_APINV);
        assertEquals(ecCreateApInvoiceProcessor, pubsubMessageProcessor2);
        PubsubMessageProcessor pubsubMessageProcessor3 =
                pubsubMessageProcessorManager.getProcessor(MessageType.IS_HANDSHAKE);
        assertEquals(isHandshakeProcessor, pubsubMessageProcessor3);
    }
}