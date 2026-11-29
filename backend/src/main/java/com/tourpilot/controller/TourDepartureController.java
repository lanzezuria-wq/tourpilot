package com.tourpilot.controller;


import com.tourpilot.dto.CreateTourDepartureRequest;
import com.tourpilot.dto.TourDepartureResponse;
import com.tourpilot.repository.TourDepartureRepository;
import com.tourpilot.repository.TourRouteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TourDepartureController {
    private final TourRouteRepository tourRouteRepository;
    private final TourDepartureRepository tourDepartureRepository;

    public TourDepartureController(
            TourRouteRepository tourRouteRepository,
            TourDepartureRepository tourDepartureRepository
    ) {
        this.tourRouteRepository = tourRouteRepository;
        this.tourDepartureRepository = tourDepartureRepository;
    }

    @GetMapping("/api/tour-routes/{routeId}/departures")
    public ResponseEntity<List<TourDepartureResponse>> listDepartures(
            @PathVariable("routeId") Long routeId
    ) {
        if (routeId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        if (tourRouteRepository.findById(routeId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<TourDepartureResponse> departures =
                tourDepartureRepository.findByRouteId(routeId);
        return ResponseEntity.ok(departures);
    }


    @PostMapping("/api/tour-routes/{routeId}/departures")
    public ResponseEntity<TourDepartureResponse> createDepartures(
            @PathVariable("routeId") Long routeId,
            @Valid @RequestBody CreateTourDepartureRequest request
    ) {
        if (routeId <= 0 || request.endDate().isBefore(request.startDate())) {
            return ResponseEntity.badRequest().build();
        }
        if (tourRouteRepository.findById(routeId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TourDepartureResponse departure = tourDepartureRepository.create(routeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(departure);
    }


}
