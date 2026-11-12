package com.tourpilot.controller;


import com.tourpilot.dto.TourRouteResponse;
import com.tourpilot.repository.TourRouteRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TourRouteController {

    private final TourRouteRepository tourRouteRepository;

    public TourRouteController(TourRouteRepository tourRouteRepository) {
        this.tourRouteRepository = tourRouteRepository;
    }


    @GetMapping("/api/tour-routes")
    public List<TourRouteResponse> listRoutes() {
        return tourRouteRepository.findAll();
    }
}
