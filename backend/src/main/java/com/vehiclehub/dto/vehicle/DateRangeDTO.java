package com.vehiclehub.dto.vehicle;

import java.time.LocalDate;

public record DateRangeDTO(
        LocalDate startDate,
        LocalDate endDate,
        String reason
) {}
