package com.tourpilot.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TourDepartureResponse (
        Long id,
        Long routeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal price,
        int capacity,
        String status

){
}
