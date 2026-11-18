package com.tourpilot.controller;


import com.tourpilot.dto.CreateTourRouteRequest;
import com.tourpilot.dto.TourRoutePageResponse;
import com.tourpilot.dto.TourRouteResponse;
import com.tourpilot.dto.UpdateTourRouteRequest;
import com.tourpilot.repository.TourRouteRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.List;

@RestController
public class TourRouteController {

    private final TourRouteRepository tourRouteRepository;

    public TourRouteController(TourRouteRepository tourRouteRepository) {
        this.tourRouteRepository = tourRouteRepository;
    }


    @GetMapping("/api/tour-routes")
    public List<TourRouteResponse> listRoutes(
            @RequestParam(name = "destination", defaultValue = "") String destination
    ) {
        String normalizedDestination = destination.strip();

        if (normalizedDestination.isEmpty()) {
            return tourRouteRepository.findAll();
        }
        return tourRouteRepository.findByDestination(normalizedDestination);
    }


    @GetMapping("/api/tour-routes/{id}")
    public ResponseEntity<TourRouteResponse> getRoute(
            @PathVariable("id") Long id
    ) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.of(tourRouteRepository.findById(id));
    }


    @PostMapping("/api/tour-routes")
    public ResponseEntity<TourRouteResponse> createRoute(
            @Valid @RequestBody CreateTourRouteRequest request
            ){
        TourRouteResponse createRoute = tourRouteRepository.create(request);

        URI location= URI.create("/api/tour-routes/" + createRoute.id());

        return ResponseEntity.created(location)
                .body(createRoute);
    }


    @PutMapping("/api/tour-routes/{id}")
    public ResponseEntity<TourRouteResponse> updateRoute(
            @PathVariable("id")Long id,
            @Valid @RequestBody UpdateTourRouteRequest request
            ){
        if (id<=0){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.of(
                tourRouteRepository.update(id, request)
        );
    }


    @DeleteMapping("/api/tour-routes/{id}")
    public ResponseEntity<Void> deleteRoute(
            @PathVariable("id") Long id
    ){
        if (id<= 0){
            return ResponseEntity.badRequest().build();
        }

        boolean deleted = tourRouteRepository.deleteById(id);

        if (!deleted){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/tour-routes/page")
    public ResponseEntity<TourRoutePageResponse> listRoutesPage(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "destination", defaultValue = "") String destination
    ){
        if (page < 1 || size < 1 || size > 100){
            return ResponseEntity.badRequest().build();
        }


        String normalizedDestination = destination.strip();
        List<TourRouteResponse> items;
        long total;

        if (normalizedDestination.isEmpty()){
            items = tourRouteRepository.findPage(page, size);
            total = tourRouteRepository.countAll();
        }else {
            items = tourRouteRepository.findPageByDestination(
                    normalizedDestination, page, size
            );
            total = tourRouteRepository.countByDestination(normalizedDestination);
        }
        TourRoutePageResponse response = new TourRoutePageResponse(
                items,
                total,
                page,
                size
        );
        return ResponseEntity.ok(response);
    }

}
