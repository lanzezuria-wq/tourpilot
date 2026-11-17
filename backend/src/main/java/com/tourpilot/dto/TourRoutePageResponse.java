package com.tourpilot.dto;

import java.util.List;

public record TourRoutePageResponse (
        List<TourRouteResponse> items,
        long total,
        int page,
        int size
){
}
