package com.vehiclehub.dto.auth;

public record SessionStatusResponse(
        boolean authenticated,
        AuthUserResponse user
) {}
