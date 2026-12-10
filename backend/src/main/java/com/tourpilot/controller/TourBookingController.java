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
import org.springframework.web.bind.annotation.*;

import java.util.List;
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


    @GetMapping("/api/tour-bookings/me")
    public ResponseEntity<List<TourBookingResponse>> listResponseEntity(
            @AuthenticationPrincipal TourUserPrincipal currentUser
    ){
        if (currentUser == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<TourBookingResponse> bookings =
                tourBookingRepository.findByUserId(currentUser.getUserId());
        return ResponseEntity.ok(bookings);
    }


    @PostMapping("/api/tour-bookings/{bookingId}/cancel")
    public ResponseEntity<TourBookingResponse> cancelBooking(
            @AuthenticationPrincipal TourUserPrincipal currentUser,
            @PathVariable("bookingId") Long bookingId
    ){
        if (currentUser == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (bookingId <= 0 ){
            return ResponseEntity.badRequest().build();
        }

        Long userId = currentUser.getUserId();
        Optional<TourBookingResponse> booking =
                tourBookingRepository.cancelPendingById(bookingId, userId);
        return ResponseEntity.of(booking);

    }

    @GetMapping("/api/operator/tour-bookings/pending")
    public ResponseEntity<List<TourBookingResponse>> listPendingBookings(){
        return ResponseEntity.ok(tourBookingRepository.findPendingBookings());
    }
}
