package com.tourpilot.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectTourBookingRequest(
        @NotBlank String reason
) {
}
