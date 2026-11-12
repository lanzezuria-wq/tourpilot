package com.tourpilot.dto;

public record TourRouteResponse (
        Long id,
        String name,
        String destination,
        int days
){

}
