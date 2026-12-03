package com.tourpilot.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import jakarta.validation.constraints.AssertTrue;

public record CreateTourDepartureRequest(
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull
        @Positive
        Integer capacity,
        OffsetDateTime reviewDeadlineAt,
        OffsetDateTime bookingDeadlineAt


) {
    @AssertTrue(message = "审核截止时间必须早于报名截止时间")
    public boolean isDeadlineOrderValid() {
        return reviewDeadlineAt == null
                || (bookingDeadlineAt != null && reviewDeadlineAt.isBefore(bookingDeadlineAt));
    }


}
