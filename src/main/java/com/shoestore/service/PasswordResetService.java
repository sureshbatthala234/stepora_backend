package com.shoestore.service;

import com.shoestore.dto.ApiResponse;
import com.shoestore.dto.ForgotPasswordResponse;
import com.shoestore.dto.ResetPasswordRequest;
import com.shoestore.dto.VerifyOtpResponse;
import com.shoestore.entity.PasswordResetOtp;
import com.shoestore.entity.Role;
import com.shoestore.entity.User;
import com.shoestore.exception.BadRequestException;
import com.shoestore.repository.JwtTokenRepository;
import com.shoestore.repository.PasswordResetOtpRepository;
import com.shoestore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESET_TOKEN_EXPIRY_MINUTES = 10;
    private static final int MAX_VERIFY_ATTEMPTS = 5;
    private static final int MAX_RESENDS = 3;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final String GENERIC_SEND_MSG =
            "If an account is registered with this email, a verification code has been sent.";

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final JwtTokenRepository jwtTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetOtpRepository otpRepository,
                                JwtTokenRepository jwtTokenRepository,
                                PasswordEncoder passwordEncoder,
                                EmailService emailService) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.jwtTokenRepository = jwtTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public ForgotPasswordResponse sendOtp(String rawEmail, Role expectedRole, boolean isResend) {
        String email = rawEmail.trim().toLowerCase();
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty() || userOpt.get().getRole() != expectedRole) {
            return new ForgotPasswordResponse(true, GENERIC_SEND_MSG);
        }

        LocalDateTime now = LocalDateTime.now();
        Optional<PasswordResetOtp> existingOpt = otpRepository.findTopByEmailAndRoleOrderByCreatedAtDesc(email, expectedRole);

        int nextResendCount = 0;
        if (existingOpt.isPresent()) {
            PasswordResetOtp existing = existingOpt.get();
            long secondsSinceLast = Duration.between(existing.getLastSentAt(), now).getSeconds();
            if (isResend && secondsSinceLast < RESEND_COOLDOWN_SECONDS) {
                long waitSec = RESEND_COOLDOWN_SECONDS - secondsSinceLast;
                throw new BadRequestException("Please wait " + waitSec + " seconds before requesting another OTP.");
            }
            if (isResend && existing.getCreatedAt().isAfter(now.minusMinutes(15))) {
                if (existing.getResendCount() >= MAX_RESENDS) {
                    throw new BadRequestException("Maximum OTP resend limit reached. Please try again later.");
                }
                nextResendCount = existing.getResendCount() + 1;
            }
        }

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        otpRepository.deleteByEmailAndRole(email, expectedRole);

        PasswordResetOtp record = new PasswordResetOtp();
        record.setEmail(email);
        record.setRole(expectedRole);
        record.setOtpHash(passwordEncoder.encode(otp));
        record.setExpiresAt(now.plusMinutes(OTP_EXPIRY_MINUTES));
        record.setUsed(false);
        record.setAttempts(0);
        record.setResendCount(nextResendCount);
        record.setLastSentAt(now);
        otpRepository.save(record);

        emailService.sendPasswordResetOtp(email, otp);
        log.info("Password reset OTP sent for {} ({})", email, expectedRole);
        return new ForgotPasswordResponse(true, GENERIC_SEND_MSG);
    }

    @Transactional(noRollbackFor = BadRequestException.class)
    public VerifyOtpResponse verifyOtp(String rawEmail, String rawOtp, Role expectedRole) {
        String email = rawEmail.trim().toLowerCase();
        PasswordResetOtp record = otpRepository.findTopByEmailAndRoleOrderByCreatedAtDesc(email, expectedRole)
                .orElseThrow(() -> new BadRequestException("Invalid or expired verification code."));

        LocalDateTime now = LocalDateTime.now();
        if (record.isUsed() || now.isAfter(record.getExpiresAt())) {
            throw new BadRequestException("Verification code has expired or already been used. Please request a new one.");
        }

        if (record.getAttempts() >= MAX_VERIFY_ATTEMPTS) {
            record.setUsed(true);
            otpRepository.save(record);
            throw new BadRequestException("Too many failed verification attempts. Please request a new OTP.");
        }

        if (!passwordEncoder.matches(rawOtp.trim(), record.getOtpHash())) {
            record.setAttempts(record.getAttempts() + 1);
            if (record.getAttempts() >= MAX_VERIFY_ATTEMPTS) {
                record.setUsed(true);
            }
            otpRepository.save(record);
            throw new BadRequestException("Invalid verification code. Please check and try again.");
        }

        String resetToken = UUID.randomUUID().toString();
        record.setUsed(true);
        record.setResetTokenHash(passwordEncoder.encode(resetToken));
        record.setResetTokenExpiresAt(now.plusMinutes(RESET_TOKEN_EXPIRY_MINUTES));
        otpRepository.save(record);

        return new VerifyOtpResponse(true, "OTP verified successfully.", resetToken);
    }

    @Transactional
    public ApiResponse resetPassword(ResetPasswordRequest request, Role expectedRole) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match.");
        }

        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .filter(u -> u.getRole() == expectedRole)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset session."));

        PasswordResetOtp record = otpRepository.findTopByEmailAndRoleOrderByCreatedAtDesc(email, expectedRole)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset session."));

        LocalDateTime now = LocalDateTime.now();
        if (record.getResetTokenHash() == null
                || record.getResetTokenExpiresAt() == null
                || now.isAfter(record.getResetTokenExpiresAt())
                || !passwordEncoder.matches(request.getResetToken().trim(), record.getResetTokenHash())) {
            throw new BadRequestException("Invalid or expired reset token. Please verify OTP again.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        jwtTokenRepository.deleteByUser(user);

        record.setResetTokenHash(null);
        record.setResetTokenExpiresAt(null);
        otpRepository.save(record);

        log.info("Password reset completed for {} ({})", email, expectedRole);
        return new ApiResponse(true, "Your password has been reset successfully!");
    }
}
