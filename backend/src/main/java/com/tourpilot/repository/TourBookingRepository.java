package com.tourpilot.repository;


import com.tourpilot.dto.TourBookingResponse;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;


@Repository
public class TourBookingRepository {
    private final JdbcClient jdbcClient;

    public TourBookingRepository(JdbcClient jdbcClient){
        this.jdbcClient = jdbcClient;
    }

    public Optional<TourBookingResponse> create(Long departureId, Long userId, int travelerCount){
        String sql = """
                insert into public.tour_bookings(departure_id, user_id, traveler_count)
                select id, :userId, :travelerCount
                from public.tour_departures
                where id = :departureId
                    and status = 'published'
                    and start_date > cast(current_timestamp at time zone 'Asia/Shanghai' as date)
                    and (booking_deadline_at is null or booking_deadline_at > current_timestamp)
                    and :travelerCount between 1 and capacity
                on conflict (user_id, departure_id) where status in ('pending','approved')
                do nothing
                returning id, departure_id , user_id, traveler_count, status, created_at
                """;

        return jdbcClient.sql(sql)
                .param("departureId",departureId)
                .param("userId",userId)
                .param("travelerCount",travelerCount)
                .query(TourBookingResponse.class)
                .optional();
    }


    public List<TourBookingResponse> findByUserId(Long userId){
        String sql = """
                select id, departure_id, user_id, traveler_count, status, created_at
                from public.tour_bookings
                where user_id = :userId
                order by created_at desc, id desc
                """;
        return jdbcClient.sql(sql)
                .param("userId", userId)
                .query(TourBookingResponse.class)
                .list();
    }
}
