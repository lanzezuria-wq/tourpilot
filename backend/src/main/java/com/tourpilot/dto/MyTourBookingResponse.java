package com.tourpilot.dto;

import java.time.OffsetDateTime;

public record MyTourBookingResponse(
        Long id,
        Long departureId,
        Long userId,
        int travelerCount,
        String status,
        OffsetDateTime createdAt,
        String rejectionReason
) {
}
