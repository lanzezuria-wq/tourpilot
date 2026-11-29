package com.tourpilot.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTourDepartureRequest (
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 8,fraction = 2)
        BigDecimal price,

        @NotNull
        @Positive
        Integer capacity
        ){
}
