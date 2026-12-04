package com.tourpilot.controller;

import com.tourpilot.dto.CreateTourBookingRequest;
import com.tourpilot.dto.TourBookingResponse;
import com.tourpilot.repository.TourBookingRepository;
import com.tourpilot.repository.TourDepartureRepository;
import com.tourpilot.security.TourUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.RestController;


import java.util.Optional;
@RestController
public class TourBookingController {
    private final TourBookingRepository tourBookingRepository;
    private final TourDepartureRepository tourDepartureRepository;

    public TourBookingController(
            TourBookingRepository tourBookingRepository,
            TourDepartureRepository tourDepartureRepository
    ){
        this.tourBookingRepository = tourBookingRepository;
        this.tourDepartureRepository = tourDepartureRepository;
    }

    @PostMapping("/api/tour-departures/{departureId}/bookings")
    public ResponseEntity<TourBookingResponse> createBooking(
            @AuthenticationPrincipal TourUserPrincipal currentUser,
            @PathVariable("departureId") Long departureId,
            @Valid @RequestBody CreateTourBookingRequest request
            ) {
        if (currentUser == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Long userId = currentUser.getUserId();

        if (departureId <= 0){
            return ResponseEntity.badRequest().build();
        }
        Optional<TourBookingResponse> booking =
                tourBookingRepository.create(departureId, userId, request.travelerCount());

        if (booking.isPresent()){
            return ResponseEntity.status(HttpStatus.CREATED).body(booking.get());
        }
        if (!tourDepartureRepository.existsById(departureId)){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
