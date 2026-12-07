package com.vehiclehub.controller;

import com.vehiclehub.config.CustomUserDetails;
import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.payment.PaymentResponse;
import com.vehiclehub.dto.payment.ProcessPaymentRequest;
import com.vehiclehub.model.enums.Role;
import com.vehiclehub.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/simulate")
    public ResponseEntity<PaymentResponse> simulatePayment(@Valid @RequestBody ProcessPaymentRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(paymentService.processSimulatedPayment(userId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> getMyPayments() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(paymentService.getMyPayments(userId));
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<PaymentResponse> getReceipt(@PathVariable Long id) {
        CustomUserDetails details = SecurityUtils.getCurrentUserDetails();
        boolean isAdmin = details.getRole() == Role.ADMIN;
        return ResponseEntity.ok(paymentService.getPaymentReceipt(id, details.getId(), isAdmin));
    }
}
