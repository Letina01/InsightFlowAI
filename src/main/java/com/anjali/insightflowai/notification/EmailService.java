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
            helper.setSubject("Your AI Business Intelligence Audit for " + companyName);
            helper.setText(buildHtmlEmail(recipientName, companyName), true);
            helper.addAttachment(reportPath.getFileName().toString(), new FileSystemResource(reportPath));
            mailSender.send(message);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send email with report", e);
        }
    }

    private String buildHtmlEmail(String recipientName, String companyName) {
        return """
                <html>
                <body style="margin:0;background:#f3f5f9;font-family:Arial,sans-serif;color:#111827;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="padding:24px 12px;">
                    <tr><td align="center">
                      <table width="640" cellpadding="0" cellspacing="0" style="max-width:640px;background:#ffffff;border:1px solid #e5e7eb;">
                        <tr>
                          <td style="padding:20px 24px;background:linear-gradient(135deg,#0f172a,#1e3a8a);color:#ffffff;">
                            <div style="font-size:18px;font-weight:700;">InsightFlowAI</div>
                            <div style="font-size:12px;opacity:.9;">AI-Powered Business Intelligence Audit</div>
                          </td>
                        </tr>
                        <tr><td style="padding:24px;">
                          <p style="margin:0 0 12px;">Hi %s,</p>
                          <p style="margin:0 0 12px;line-height:1.55;">
                            Thank you for submitting your company details. Your personalized intelligence audit for
                            <strong>%s</strong> is attached.
                          </p>
                          <p style="margin:0 0 12px;line-height:1.55;">
                            The report includes executive insights, AI readiness scoring, website and conversion observations,
                            and practical automation opportunities tailored to your business context.
                          </p>
                          <p style="margin:0;line-height:1.55;">
                            Regards,<br/>
                            <strong>InsightFlowAI Team</strong>
                          </p>
                        </td></tr>
                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(recipientName, companyName);
    }
}
