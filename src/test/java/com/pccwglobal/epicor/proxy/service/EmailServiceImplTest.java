package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.common.EmailRequest;
import com.pccwglobal.epicor.proxy.vo.common.Recipient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.ITemplateEngine;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmailServiceImplTest {

    @Mock
    ITemplateEngine templateEngine;
    @Mock
    JavaMailSender mailSender;

    @Mock
    MimeMessage mimeMessage;

    @InjectMocks
    EmailServiceImpl emailServiceImpl;

    @Test
    public void testSendEmailNoRecipient() {
        EmailRequest emailRequest = new EmailRequest();

        emailServiceImpl.sendEmail(emailRequest);
    }

    @Test
    public void testSendEmail() throws MessagingException {

        EmailRequest emailRequest =
                EmailRequest
                        .EmailRequestBuilder
                        .anEmailRequest()
                        .withFrom("sender@abc.com")
                        .withRecipients(Arrays.asList(
                                new Recipient(Message.RecipientType.TO, "recipient@abc.com"),
                                new Recipient(Message.RecipientType.CC, "recipient@abc.com"),
                                new Recipient(Message.RecipientType.BCC, "recipient@abc.com")))
                        .withSubject("subject")
                        .withText("text")
                        .build();
        when(mimeMessage.getAllRecipients()).thenReturn(new Address[]{});
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailServiceImpl.sendEmail(emailRequest);
    }

    @Test
    public void testSendPoGeneratedEmail() throws MessagingException {
        emailServiceImpl.setSender("sender@abc.com");
        when(templateEngine.process(eq("po_generated"), any())).thenReturn("content");
        when(mimeMessage.getAllRecipients()).thenReturn(new Address[]{});
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        emailServiceImpl.sendPoGeneratedEmail(Arrays.asList(
                new Recipient(Message.RecipientType.TO, "recipient@abc.com"),
                new Recipient(Message.RecipientType.CC, "recipient@abc.com"),
                new Recipient(Message.RecipientType.BCC, "recipient@abc.com")),
                "PO123", 123);
    }
}
