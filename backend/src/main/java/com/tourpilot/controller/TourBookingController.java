package com.tourpilot.controller;

import com.tourpilot.dto.CreateTourBookingRequest;
import com.tourpilot.dto.MyTourBookingResponse;
import com.tourpilot.dto.RejectTourBookingRequest;
import com.tourpilot.dto.TourBookingResponse;
import com.tourpilot.repository.TourBookingRepository;
import com.tourpilot.repository.TourDepartureRepository;
import com.tourpilot.security.TourUserPrincipal;
import com.tourpilot.service.TourBookingService;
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
    private final TourBookingService tourBookingService;

    public TourBookingController(
            TourBookingRepository tourBookingRepository,
            TourDepartureRepository tourDepartureRepository,
            TourBookingService tourBookingService
    ) {
        this.tourBookingRepository = tourBookingRepository;
        this.tourDepartureRepository = tourDepartureRepository;
        this.tourBookingService = tourBookingService;
    }

    @PostMapping("/api/tour-departures/{departureId}/bookings")
    public ResponseEntity<TourBookingResponse> createBooking(
            @AuthenticationPrincipal TourUserPrincipal currentUser,
            @PathVariable("departureId") Long departureId,
            @Valid @RequestBody CreateTourBookingRequest request
    ) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Long userId = currentUser.getUserId();

        if (departureId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Optional<TourBookingResponse> booking =
                tourBookingRepository.create(departureId, userId, request.travelerCount());

        if (booking.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(booking.get());
        }
        if (!tourDepartureRepository.existsById(departureId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }


    @GetMapping("/api/tour-bookings/me")
    public ResponseEntity<List<MyTourBookingResponse>> listResponseEntity(
            @AuthenticationPrincipal TourUserPrincipal currentUser
    ) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        List<MyTourBookingResponse> bookings =
                tourBookingRepository.findByUserId(currentUser.getUserId());
        return ResponseEntity.ok(bookings);
    }


    @PostMapping("/api/tour-bookings/{bookingId}/cancel")
    public ResponseEntity<TourBookingResponse> cancelBooking(
            @AuthenticationPrincipal TourUserPrincipal currentUser,
            @PathVariable("bookingId") Long bookingId
    ) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (bookingId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = currentUser.getUserId();
        Optional<TourBookingResponse> booking =
                tourBookingRepository.cancelPendingById(bookingId, userId);
        return ResponseEntity.of(booking);

    }

    @GetMapping("/api/operator/tour-bookings/pending")
    public ResponseEntity<List<TourBookingResponse>> listPendingBookings() {
        return ResponseEntity.ok(tourBookingRepository.findPendingBookings());
    }

    @PostMapping("/api/operator/tour-bookings/{bookingId}/approve")
    public ResponseEntity<TourBookingResponse> approveBooking(
            @PathVariable("bookingId") Long bookingId,
            @AuthenticationPrincipal TourUserPrincipal currentUser
    ) {
        if (bookingId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Optional<TourBookingResponse> approved =
                tourBookingService.approveBooking(bookingId, currentUser.getUserId());
        if (approved.isPresent()) {
            return ResponseEntity.ok(approved.get());
        }
        if (!tourBookingRepository.existsById(bookingId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PostMapping("/api/operator/tour-bookings/{bookingId}/reject")
    public ResponseEntity<TourBookingResponse> rejectBooking(
            @PathVariable("bookingId") Long bookingId,
            @AuthenticationPrincipal TourUserPrincipal currentUser,
            @Valid @RequestBody RejectTourBookingRequest request
    ) {
        if (bookingId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Optional<TourBookingResponse> rejected = tourBookingRepository.rejectPendingById(
                bookingId,
                currentUser.getUserId(),
                request.reason()
        );

        if (rejected.isPresent()) {
            return ResponseEntity.ok(rejected.get());
        }

        if (!tourBookingRepository.existsById(bookingId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
