package com.tourpilot.controller;


import com.tourpilot.dto.TourRouteResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TourRouteController {

    @GetMapping("/api/tour-routes")
    public List<TourRouteResponse> listRoutes() {
        TourRouteResponse hangzhouRoute = new TourRouteResponse(
                1L,
                "杭州西湖一日游",
                "杭州",
                1
        );

        TourRouteResponse suzhouRoute = new TourRouteResponse(
                2L,
                "苏州园林两日游",
                "苏州",
                2
        );
        return List.of(hangzhouRoute, suzhouRoute);
    }
}
