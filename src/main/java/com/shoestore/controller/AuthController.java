package com.shoestore.controller;

import com.shoestore.dto.*;
import com.shoestore.entity.Role;
import com.shoestore.entity.User;
import com.shoestore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerCustomer(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.registerCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<MeResponse> loginCustomer(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        MeResponse meResponse = authService.loginCustomer(request, response);
        return ResponseEntity.ok(meResponse);
    }

    @PostMapping("/admin/register")
    public ResponseEntity<UserResponse> registerAdmin(@Valid @RequestBody AdminRegisterRequest request) {
        UserResponse response = authService.registerAdmin(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/admin/login")
    public ResponseEntity<MeResponse> loginAdmin(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        MeResponse meResponse = authService.loginAdmin(request, response);
        return ResponseEntity.ok(meResponse);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotCustomerPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.initiatePasswordReset(request.getEmail(), Role.CUSTOMER));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetCustomerPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request, Role.CUSTOMER));
    }

    @PostMapping("/admin/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotAdminPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.initiatePasswordReset(request.getEmail(), Role.ADMIN));
    }

    @PostMapping("/admin/reset-password")
    public ResponseEntity<ApiResponse> resetAdminPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request, Role.ADMIN));
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> getMe(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(authService.getMe(user));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChangePasswordRequest request) {
        return ResponseEntity.ok(authService.changePassword(user, request));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        String token = (String) request.getAttribute("currentToken");
        if (token == null && request.getCookies() != null) {
            for (var c : request.getCookies()) {
                if ("jwt".equals(c.getName()) || "token".equals(c.getName())) {
                    token = c.getValue();
                    break;
                }
            }
        }
        authService.logout(token, response);
        return ResponseEntity.ok(new ApiResponse(true, "Logged out successfully"));
    }
}
