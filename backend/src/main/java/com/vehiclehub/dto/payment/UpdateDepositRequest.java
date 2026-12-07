package com.vehiclehub.dto.payment;

import com.vehiclehub.model.enums.DepositStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDepositRequest(
        @NotNull(message = "Deposit status is required")
        DepositStatus depositStatus
) {}
