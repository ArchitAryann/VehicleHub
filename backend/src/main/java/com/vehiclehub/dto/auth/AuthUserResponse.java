package com.vehiclehub.dto.auth;

import com.vehiclehub.model.User;
import com.vehiclehub.model.enums.Role;
import java.time.Instant;

public record AuthUserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String driverLicenseNumber,
        String address,
        Role role,
        boolean active,
        Instant createdAt
) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getDriverLicenseNumber(),
                user.getAddress(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
