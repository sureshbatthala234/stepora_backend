package com.shoestore.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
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
            throw new IllegalStateException("SMTP MAIL_USERNAME is not configured.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Stepora – Password Reset Verification");
        message.setText(
                "Hello,\n\n" +
                "We received a request to reset your Stepora account password.\n\n" +
                "Your verification code is: " + otp + "\n\n" +
                "This OTP expires in 5 minutes. Do not share this code with anyone.\n\n" +
                "If you did not request a password reset, please ignore this email.\n\n" +
                "Thank you,\n" +
                "Stepora Footwear Team."
        );

        mailSender.send(message);
        log.info("Password reset OTP email dispatched to {}", toEmail);
    }
}
