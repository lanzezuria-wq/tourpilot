package com.tourpilot.service;

import com.tourpilot.dto.TourBookingResponse;
import com.tourpilot.repository.TourBookingRepository;
import com.tourpilot.repository.TourDepartureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TourBookingService {
    private final TourBookingRepository bookingRepository;
    private final TourDepartureRepository departureRepository;

    public TourBookingService(
            TourBookingRepository bookingRepository,
            TourDepartureRepository departureRepository
    ){
        this.bookingRepository = bookingRepository;
        this.departureRepository = departureRepository;
    }
    //并发,把锁团期,算余位,更新排名放一个事务里
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Optional<TourBookingResponse> approveBooking(Long bookingId,Long reviewerId){
        Optional<TourBookingResponse> pending = bookingRepository.findPendingById(bookingId);
        if (pending.isEmpty()){
            return Optional.empty();
        }
        TourBookingResponse booking = pending.get();
        Long departureId = booking.departureId();
        Optional<Integer> capacity = departureRepository.lockCapacityById(departureId);
        if (capacity.isEmpty()){
            return Optional.empty();
        }

        long occupied = bookingRepository.countApprovedTravelers(departureId);
        long available = capacity.get() -occupied;
        if (booking.travelerCount() > available){
            return Optional.empty();
        }

        return bookingRepository.approvePendingById(bookingId, reviewerId);

    }
}
