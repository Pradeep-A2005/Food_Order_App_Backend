package com.foodorder.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender, @Value("${app.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendRegistrationEmail(String recipientEmail, String recipientName) {
        sendEmail(
                recipientEmail,
                "Welcome to Food Order App",
                "Hello " + recipientName + ",\n\nYour account has been created successfully."
        );
    }

    public void sendOrderPlacedEmail(String recipientEmail, String recipientName, Long orderId) {
        sendEmail(
                recipientEmail,
                "Order Placed Successfully",
                "Hello " + recipientName + ",\n\nYour order #" + orderId + " has been placed successfully."
        );
    }

    public void sendOrderCancelledEmail(String recipientEmail, String recipientName, Long orderId) {
        sendEmail(
                recipientEmail,
                "Order Cancelled",
                "Hello " + recipientName + ",\n\nYour order #" + orderId + " has been cancelled."
        );
    }

    private void sendEmail(String recipientEmail, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(recipientEmail);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
            logger.info("Email sent successfully to {}", recipientEmail);
        } catch (Exception exception) {
            logger.warn("Email sending failed for {}: {}", recipientEmail, exception.getMessage());
        }
    }
}
