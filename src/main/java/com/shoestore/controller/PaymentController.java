package com.shoestore.controller;

import com.shoestore.dto.PaymentCreateResponse;
import com.shoestore.dto.PaymentVerifyRequest;
import com.shoestore.dto.PaymentVerifyResponse;
import com.shoestore.entity.User;
import com.shoestore.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<PaymentCreateResponse> createOrder(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(paymentService.createOrder(user));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentVerifyResponse> verifyPayment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentVerifyRequest request) {
        return ResponseEntity.ok(paymentService.verifyPayment(user, request));
    }
}
