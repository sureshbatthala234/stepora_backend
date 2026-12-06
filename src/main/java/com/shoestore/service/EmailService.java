package com.shoestore.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoestore.exception.BadRequestException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final URI BREVO_API_URI = URI.create("https://api.brevo.com/v3/smtp/email");

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String mailHost;

    @Value("${app.mail.sender-email:${spring.mail.username:}}")
    private String fromEmail;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.brevo-api-key:}")
    private String brevoApiKey;

    public EmailService(JavaMailSender mailSender, ObjectMapper objectMapper) {
        this.mailSender = mailSender;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public void sendPasswordResetOtp(String toEmail, String otp) {
        if (fromEmail == null || fromEmail.isBlank()) {
            log.error("Email delivery failed: MAIL_USERNAME is not configured.");
            throw new BadRequestException("Email service is not configured. Please check sender configuration.");
        }

        String subject = "Stepora Footwear – Password Reset OTP";
        String htmlBody = """
            <div style="font-family: Arial, sans-serif; line-height: 1.6; color: #0f172a; max-width: 520px;">
              <p>Hello,</p>
              <p>We received a request to reset your Stepora Footwear account password.</p>
              <p style="font-size: 16px;">Your OTP is: <strong style="font-size: 20px; letter-spacing: 2px;">%s</strong></p>
              <p>This OTP expires in 5 minutes. Do not share it with anyone.</p>
              <p>If you did not request this password reset, please ignore this email.</p>
              <p>Regards,<br/>Stepora Footwear Team</p>
            </div>
            """.formatted(otp);

        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            sendViaBrevoHttps(toEmail, subject, htmlBody);
            return;
        }

        if (mailPassword == null || mailPassword.isBlank()) {
            log.error("Email delivery failed: neither BREVO_API_KEY nor MAIL_PASSWORD is configured.");
            throw new BadRequestException("Email service is not configured. Please check email credentials.");
        }

        sendViaSmtpWithSslFallback(toEmail, subject, htmlBody);
    }

    private void sendViaBrevoHttps(String toEmail, String subject, String htmlBody) {
        try {
            Map<String, Object> payload = Map.of(
                    "sender", Map.of("name", "Stepora Footwear", "email", fromEmail.trim()),
                    "to", List.of(Map.of("email", toEmail)),
                    "subject", subject,
                    "htmlContent", htmlBody
            );
            String json = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder(BREVO_API_URI)
                    .timeout(Duration.ofSeconds(10))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", brevoApiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Brevo HTTPS API error ({}): {}", response.statusCode(), response.body());
                throw new BadRequestException("Unable to send OTP email (Brevo HTTP " + response.statusCode() + ").");
            }
            log.info("Password reset OTP email delivered via Brevo HTTPS API to {}", toEmail);
        } catch (IOException ex) {
            log.error("Failed to send OTP email via Brevo HTTPS API to {}: {}", toEmail, ex.getMessage());
            throw new BadRequestException("Unable to send OTP email (" + rootClass(ex) + ").");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while sending OTP email via Brevo HTTPS API to {}", toEmail);
            throw new BadRequestException("Unable to send OTP email right now.");
        }
    }

    private void sendViaSmtpWithSslFallback(String toEmail, String subject, String htmlBody) {
        try {
            sendWithSender(mailSender, toEmail, subject, htmlBody);
            log.info("Password reset OTP email delivered via primary SMTP to {}", toEmail);
        } catch (MailAuthenticationException authEx) {
            log.error("SMTP authentication failed for {}: {}", fromEmail, authEx.getMessage());
            throw new BadRequestException("SMTP authentication failed. Verify Gmail App Password.");
        } catch (MailException | MessagingException primaryEx) {
            log.warn("Primary SMTP failed ({}), retrying SMTPS SSL on port 465...", rootMessage(primaryEx));
            try {
                JavaMailSenderImpl sslSender = buildSslFallbackSender();
                sendWithSender(sslSender, toEmail, subject, htmlBody);
                log.info("Password reset OTP email delivered via SMTPS port 465 to {}", toEmail);
            } catch (MailAuthenticationException authEx) {
                log.error("SMTPS 465 authentication failed for {}: {}", fromEmail, authEx.getMessage());
                throw new BadRequestException("SMTP authentication failed. Verify Gmail App Password.");
            } catch (MailException | MessagingException fallbackEx) {
                log.error("Failed to send OTP email to {} (587 & 465): {}", toEmail, rootMessage(fallbackEx));
                throw new BadRequestException("Unable to send OTP email (" + rootClass(fallbackEx) + "). Please try again later.");
            }
        }
    }

    private void sendWithSender(JavaMailSender sender, String toEmail, String subject, String htmlBody)
            throws MessagingException {
        MimeMessage mimeMessage = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
        helper.setFrom(fromEmail.trim());
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        sender.send(mimeMessage);
    }

    private JavaMailSenderImpl buildSslFallbackSender() {
        JavaMailSenderImpl impl = new JavaMailSenderImpl();
        impl.setHost(mailHost);
        impl.setPort(465);
        impl.setUsername(fromEmail.trim());
        impl.setPassword(mailPassword);

        Properties props = impl.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.ssl.trust", mailHost);
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "8000");
        props.put("mail.smtp.writetimeout", "8000");
        return impl;
    }

    private String rootMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getClass().getSimpleName() + ": " + cur.getMessage();
    }

    private String rootClass(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getClass().getSimpleName();
    }
}
