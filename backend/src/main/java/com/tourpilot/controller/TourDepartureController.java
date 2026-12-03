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
import java.util.Optional;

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

    @GetMapping("/api/tour-routes/{routeId}/departures/bookable")
    public ResponseEntity<List<TourDepartureResponse>> listBookableDepartures(
            @PathVariable("routeId") Long routeId
    ) {
        if (routeId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        if (tourRouteRepository.findById(routeId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<TourDepartureResponse> departures =
                tourDepartureRepository.findBookableByRouteId(routeId);
        return ResponseEntity.ok(departures);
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

    //添加团期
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

    //发布:尝试发布,成功返回更新后的团期.没更新到,再查这条团期是否存在
    @PostMapping("/api/tour-departures/{departureId}/publish")
    public ResponseEntity<TourDepartureResponse> publishDeparture(
            @PathVariable("departureId") Long departureId
    ){
        if (departureId <= 0){
            return ResponseEntity.badRequest().build();
        }

        Optional<TourDepartureResponse> published = tourDepartureRepository.publish(departureId);
        if (published.isPresent()){
            return ResponseEntity.ok(published.get());
        }


        if (!tourDepartureRepository.existsById(departureId)){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PostMapping("/api/tour-departures/{departureId}/reject")
    public ResponseEntity<TourDepartureResponse> rejectDeparture(
            @PathVariable("departureId") Long departureId
    ){
        if (departureId <= 0){
            return ResponseEntity.badRequest().build();
        }

        Optional<TourDepartureResponse> rejected = tourDepartureRepository.reject(departureId);
        if (rejected.isPresent()){
            return ResponseEntity.ok(rejected.get());
        }
        if (!tourDepartureRepository.existsById(departureId)){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }


}
