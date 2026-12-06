package com.shoestore.service;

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

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetOtp(String toEmail, String otp) {
        if (fromEmail == null || fromEmail.isBlank()) {
            log.error("SMTP delivery failed: MAIL_USERNAME is not configured.");
            throw new BadRequestException("Email service is not configured. Please contact support.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Stepora Footwear – Password Reset OTP");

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

            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
            log.info("Password reset OTP email delivered to {}", toEmail);
        } catch (MailException | MessagingException ex) {
            log.error("Failed to send password reset OTP email to {}: {}", toEmail, ex.getMessage());
            throw new BadRequestException("Unable to send OTP email right now. Please try again later.");
        }
    }
}
