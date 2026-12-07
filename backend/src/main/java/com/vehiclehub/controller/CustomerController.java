package com.vehiclehub.controller;

import com.vehiclehub.config.SecurityUtils;
import com.vehiclehub.dto.auth.AuthUserResponse;
import com.vehiclehub.dto.common.MessageResponse;
import com.vehiclehub.dto.customer.ChangePasswordRequest;
import com.vehiclehub.dto.customer.CustomerDashboardResponse;
import com.vehiclehub.dto.customer.UpdateProfileRequest;
import com.vehiclehub.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public ResponseEntity<AuthUserResponse> getProfile() {
        return ResponseEntity.ok(customerService.getProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<AuthUserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(customerService.updateProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        customerService.changePassword(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully."));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<CustomerDashboardResponse> getDashboard() {
        return ResponseEntity.ok(customerService.getDashboard(SecurityUtils.getCurrentUserId()));
    }
}
