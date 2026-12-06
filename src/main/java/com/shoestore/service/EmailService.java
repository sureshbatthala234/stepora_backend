package com.shoestore.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoestore.exception.BadRequestException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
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

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final URI BREVO_API_URI = URI.create("https://api.brevo.com/v3/smtp/email");

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${app.mail.sender-email:${spring.mail.username:}}")
    private String fromEmail;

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
            throw new BadRequestException("Email service is not configured. Please contact support.");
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

        sendViaSmtp(toEmail, subject, htmlBody);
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
                throw new BadRequestException("Unable to send OTP email right now. Please try again later.");
            }
            log.info("Password reset OTP email delivered via Brevo HTTPS API to {}", toEmail);
        } catch (IOException ex) {
            log.error("Failed to send OTP email via Brevo HTTPS API to {}: {}", toEmail, ex.getMessage());
            throw new BadRequestException("Unable to send OTP email right now. Please try again later.");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while sending OTP email via Brevo HTTPS API to {}", toEmail);
            throw new BadRequestException("Unable to send OTP email right now. Please try again later.");
        }
    }

    private void sendViaSmtp(String toEmail, String subject, String htmlBody) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail.trim());
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
            log.info("Password reset OTP email delivered via SMTP to {}", toEmail);
        } catch (MailException | MessagingException ex) {
            log.error("Failed to send password reset OTP email via SMTP to {}: {}", toEmail, ex.getMessage());
            throw new BadRequestException("Unable to send OTP email right now. Please try again later.");
        }
    }
}
