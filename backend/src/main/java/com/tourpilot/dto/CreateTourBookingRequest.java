package com.tourpilot.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTourBookingRequest(
        @NotNull @Positive Integer travelerCount
) {
}
