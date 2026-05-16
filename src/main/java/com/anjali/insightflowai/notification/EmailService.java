package com.anjali.insightflowai.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.nio.file.Path;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final String fromEmail;

    public EmailService(JavaMailSender mailSender, @Value("${app.mail.from:no-reply@insightflow.local}") String fromEmail) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public void sendReport(String toEmail, String recipientName, String companyName, Path reportPath) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Personalized " + companyName + " Audit Report");
            helper.setText(
                    "Hi " + recipientName + ",\n\n" +
                            "Thanks for submitting your details. Attached is your personalized audit report for " + companyName + ".\n\n" +
                            "Regards,\nInsightFlowAI",
                    false
            );
            helper.addAttachment(reportPath.getFileName().toString(), new FileSystemResource(reportPath));
            mailSender.send(message);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send email with report", e);
        }
    }
}
