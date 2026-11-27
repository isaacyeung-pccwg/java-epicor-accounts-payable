package com.pccwglobal.epicor.proxy.service;

import com.pccwglobal.epicor.proxy.vo.common.Attachment;
import com.pccwglobal.epicor.proxy.vo.common.EmailRequest;
import com.pccwglobal.epicor.proxy.vo.common.Recipient;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailServiceImpl implements EmailService {

    private Logger log = LoggerFactory.getLogger(getClass());

    private final ITemplateEngine templateEngine;
    private final JavaMailSender mailSender;

    @Value("${ap.host}")
    private String host;

    @Value("${ap.sender}")
    private String sender;

    @Value("${ap.senderPerson}")
    private String senderPerson;

    public EmailServiceImpl(ITemplateEngine templateEngine, JavaMailSender mailSender) {
        this.templateEngine = templateEngine;
        this.mailSender = mailSender;
    }

    @Override
    public void sendEmail(EmailRequest emailRequest) {

        if (emailRequest.getRecipients() == null || emailRequest.getRecipients().isEmpty()) {
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setSubject(emailRequest.getSubject());
            if (StringUtils.isNotBlank(emailRequest.getFromPerson())) {
                helper.setFrom(emailRequest.getFrom(), emailRequest.getFromPerson());
            } else {
                helper.setFrom(emailRequest.getFrom());
            }
            for (Recipient recipient : emailRequest.getRecipients()) {
                if (recipient.getRecipientType().equals(Message.RecipientType.TO)) {
                    helper.addTo(recipient.getEmailAddress(), recipient.getName());
                } else if (recipient.getRecipientType().equals(Message.RecipientType.CC)) {
                    helper.addCc(recipient.getEmailAddress(), recipient.getName());
                } else if (recipient.getRecipientType().equals(Message.RecipientType.BCC)) {
                    helper.addBcc(recipient.getEmailAddress(), recipient.getName());
                }
            }
            helper.setText(emailRequest.getText(), true);
            helper.setValidateAddresses(true);
            for (Attachment attachment : emailRequest.getAttachments()) {
                helper.addAttachment(attachment.getFileName(), new ByteArrayResource(
                        attachment.getInput() != null ? IOUtils.toByteArray(attachment.getInput()) : attachment.getBytes()));
            }

            log.debug(
                    "Sending message to {}",
                    Arrays.stream(message.getAllRecipients())
                            .map(Address::toString)
                            .collect(Collectors.toList()));

            mailSender.send(message);
            log.debug(
                    "Email '{}' successfully delivered to {} with attachment {}",
                    emailRequest.getSubject(),
                    emailRequest.getRecipients().stream()
                            .map(Recipient::getEmailAddress)
                            .collect(Collectors.toSet()),
                    emailRequest.getAttachments().stream()
                            .map(Attachment::getFileName)
                            .collect(Collectors.toSet()));
        } catch (MessagingException | IOException e) {
            log.error("Error occurred while sending email:" + e.getMessage(), e);
        }
    }

    @Override
    public void sendPoGeneratedEmail(List<Recipient> recipients, String poNum, Integer prId) {
        Context context = new Context();
        context.setVariable("poNum", poNum);
        context.setVariable("prId", prId);

        String content = templateEngine.process("po_generated", context);

        EmailRequest request =
                EmailRequest.EmailRequestBuilder.anEmailRequest()
                        .withFrom(sender)
                        .withText(content)
                        .withRecipients(recipients)
                        .withSubject("PR" + prId + ": PO Generated")
                        .build();

        sendEmail(request);
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getSenderPerson() {
        return senderPerson;
    }

    public void setSenderPerson(String senderPerson) {
        this.senderPerson = senderPerson;
    }
}
