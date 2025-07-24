package com.quicksight.communication;

import com.quicksight.alerts.model.Alert;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@RequiredArgsConstructor
public class EmailNotificationService implements NotificationSender {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${alert.email.to}")
    private String recipientEmail;


    @Value("${spring.mail.username}")
    private String senderEmail;

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);

    @Override
    public void send(Alert alert) {
        String subject = "QuickSight Alert: " + alert.getSeverity().toString().toUpperCase() + " - " + alert.getTitle();

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setFrom(senderEmail);


            Context context = new Context();
            context.setVariable("alertTitle", alert.getTitle());
            context.setVariable("alertMessage", alert.getMessage());
            context.setVariable("alertSeverity", alert.getSeverity().toString().toUpperCase());
            context.setVariable("serviceName", alert.getService() != null ? alert.getService().getServiceName() : "N/A");
            context.setVariable("timestamp", alert.getTimestamp());



            String htmlContent = templateEngine.process("alert-email-template", context);

            helper.setText(htmlContent, true);

            mailSender.send(message);
            logger.info("Alert email (HTML) sent to {}", recipientEmail);

        } catch (MessagingException e) {
            logger.error("Failed to send HTML alert email to {}: {}", recipientEmail, e.getMessage(), e);
        } catch (Exception e) {
            logger.error("An unexpected error occurred while preparing/sending alert email: {}", e.getMessage(), e);
        }
    }
}