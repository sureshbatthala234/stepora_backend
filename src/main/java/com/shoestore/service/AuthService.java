package com.shoestore.service;

import com.shoestore.dto.*;
import com.shoestore.entity.JwtToken;
import com.shoestore.entity.Role;
import com.shoestore.entity.User;
import com.shoestore.exception.BadRequestException;
import com.shoestore.exception.DuplicateResourceException;
import com.shoestore.exception.ForbiddenException;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.exception.UnauthorizedException;
import com.shoestore.repository.JwtTokenRepository;
import com.shoestore.repository.UserRepository;
import com.shoestore.security.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final JwtTokenRepository jwtTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       JwtTokenRepository jwtTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtTokenRepository = jwtTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Value("${app.jwt.expiry-minutes:120}")
    private long expiryMinutes;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, ResetCodeEntry> resetCodes = new ConcurrentHashMap<>();

    private record ResetCodeEntry(String code, LocalDateTime expiresAt) {}

    @Transactional
    public UserResponse registerCustomer(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER) // Strictly CUSTOMER
                .build();

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    @Transactional
    public MeResponse loginCustomer(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // If the account is an ADMIN, return 403
        if (user.getRole() == Role.ADMIN) {
            throw new ForbiddenException("Admin account cannot login through customer portal. Please use Admin Login.");
        }

        return createSessionAndSendCookie(user, response);
    }

    @Transactional
    public UserResponse registerAdmin(AdminRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN) // Admin role
                .build();

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    @Transactional
    public MeResponse loginAdmin(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // If the account is a CUSTOMER, return 403
        if (user.getRole() == Role.CUSTOMER) {
            throw new ForbiddenException("Customer account cannot login through admin portal.");
        }

        return createSessionAndSendCookie(user, response);
    }

    @Transactional(readOnly = true)
    public ForgotPasswordResponse initiatePasswordReset(String rawEmail, Role expectedRole) {
        String email = rawEmail.trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + email));

        if (user.getRole() != expectedRole) {
            throw new ForbiddenException("This email belongs to a " + user.getRole().name()
                    + " account. Please use the appropriate portal to reset your password.");
        }

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        String key = expectedRole.name() + ":" + email;
        resetCodes.put(key, new ResetCodeEntry(code, LocalDateTime.now().plusMinutes(15)));
        log.info("Generated password reset code for {} ({}): {}", email, expectedRole, code);

        return new ForgotPasswordResponse(
                true,
                "Password reset code generated for " + email + " (valid for 15 minutes).",
                code
        );
    }

    @Transactional
    public ApiResponse resetPassword(ResetPasswordRequest request, Role expectedRole) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + email));

        if (user.getRole() != expectedRole) {
            throw new ForbiddenException("This email belongs to a " + user.getRole().name()
                    + " account. Please use the appropriate portal to reset your password.");
        }

        String key = expectedRole.name() + ":" + email;
        ResetCodeEntry entry = resetCodes.get(key);
        if (entry == null || LocalDateTime.now().isAfter(entry.expiresAt())) {
            resetCodes.remove(key);
            throw new BadRequestException("Reset code is invalid or expired. Please request a new one.");
        }

        if (!entry.code().equals(request.getResetCode().trim())) {
            throw new BadRequestException("Incorrect reset code. Please check and try again.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        jwtTokenRepository.deleteByUser(user);
        resetCodes.remove(key);
        log.info("Password reset successfully for {} ({})", email, expectedRole);

        return new ApiResponse(true, "Password reset successfully. You can now sign in with your new password.");
    }

    @Transactional
    public ApiResponse changePassword(User user, ChangePasswordRequest request) {
        if (user == null) {
            throw new UnauthorizedException("Not logged in");
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed successfully for user {}", user.getUsername());

        return new ApiResponse(true, "Password updated successfully!");
    }

    public MeResponse getMe(User user) {
        if (user == null) {
            throw new UnauthorizedException("Not logged in");
        }
        return MeResponse.builder()
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public void logout(String token, HttpServletResponse response) {
        if (token != null) {
            jwtTokenRepository.deleteByToken(token);
        }

        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite(cookieSameSite)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private MeResponse createSessionAndSendCookie(User user, HttpServletResponse response) {
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expiryMinutes);

        JwtToken jwtToken = JwtToken.builder()
                .user(user)
                .token(token)
                .expiresAt(expiresAt)
                .build();
        jwtTokenRepository.save(jwtToken);

        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(expiryMinutes * 60)
                .sameSite(cookieSameSite)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return MeResponse.builder()
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    public UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
