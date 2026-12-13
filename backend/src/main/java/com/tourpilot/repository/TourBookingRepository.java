package com.tourpilot.repository;


import com.tourpilot.dto.MyTourBookingResponse;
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
                select d.id, :userId, :travelerCount
                from public.tour_departures d
                where d.id = :departureId
                    and d.status = 'published'
                    and d.start_date > cast(current_timestamp at time zone 'Asia/Shanghai' as date)
                    and (d.booking_deadline_at is null or d.booking_deadline_at > current_timestamp)
                    and :travelerCount between 1 and d.capacity - coalesce((
                    select sum(b.traveler_count)
                    from public.tour_bookings b
                    where b.departure_id = d.id
                        and b.status = 'approved'
                    ), 0)
                    and (d.booking_deadline_at is null or d.booking_deadline_at > current_timestamp)
                    and (d.review_deadline_at is null or d.review_deadline_at > current_timestamp)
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


    public List<MyTourBookingResponse> findByUserId(Long userId){
        String sql = """
                select id, departure_id, user_id, traveler_count, status, created_at, rejection_reason
                from public.tour_bookings
                where user_id = :userId
                order by created_at desc, id desc
                """;
        return jdbcClient.sql(sql)
                .param("userId", userId)
                .query(MyTourBookingResponse.class)
                .list();
    }

    public Optional<TourBookingResponse> cancelPendingById(Long bookingId,Long userId){
        String sql = """
                update public.tour_bookings
                set status = 'cancelled'
                where id = :bookingId
                    and user_id = :userId
                    and status = 'pending'
                returning id, departure_id, user_id, traveler_count, status, created_at
                """;

        return jdbcClient.sql(sql)
                .param("bookingId", bookingId)
                .param("userId", userId)
                .query(TourBookingResponse.class)
                .optional();
    }

    public List<TourBookingResponse> findPendingBookings(){
        String sql = """
                select id, departure_id, user_id, traveler_count, status, created_at
                from public.tour_bookings
                where status = 'pending'
                order by created_at, id
                """;

        return jdbcClient.sql(sql)
                .query(TourBookingResponse.class)
                .list();
    }

    public long countApprovedTravelers(Long departureId){
        String sql = """
                select coalesce(sum(traveler_count), 0)
                from public.tour_bookings
                where departure_id = :departureId
                    and status = 'approved'
                """;

        return  jdbcClient.sql(sql)
                .param("departureId" , departureId)
                .query(Long.class)
                .single();
    }

    public Optional<TourBookingResponse> findPendingById(Long bookingId){
        String sql = """
                select id, departure_id, user_id, traveler_count, status, created_at
                from public.tour_bookings
                where id = :bookingId and status = 'pending'
                """;

        return jdbcClient.sql(sql)
                .param("bookingId",bookingId)
                .query(TourBookingResponse.class)
                .optional();
    }

    public Optional<TourBookingResponse> approvePendingById(Long bookingId, Long reviewerId){
        String sql = """
                update public.tour_bookings b
                set status = 'approved',
                    reviewed_by = :reviewerId,
                    reviewed_at = statement_timestamp()
                from public.tour_departures d
                where b.id = :bookingId
                    and b.status = 'pending'
                    and b.departure_id = d.id
                    and d.status = 'published'
                    and d.start_date > cast(statement_timestamp() at time zone 'Asia/Shanghai' as date)
                    and (d.review_deadline_at is null or d.review_deadline_at > statement_timestamp())
                returning b.id, b.departure_id, b.user_id, b.traveler_count, b.status, b.created_at
                """;

        return jdbcClient.sql(sql)
                .param("bookingId",bookingId)
                .param("reviewerId",reviewerId)
                .query(TourBookingResponse.class)
                .optional();
    }

    public boolean existsById(Long bookingId){
        String sql = """
                select exists(
                select 1 from public.tour_bookings where id = :bookingId
                )
                """;
        return jdbcClient.sql(sql)
                .param("bookingId", bookingId)
                .query(Boolean.class)
                .single();
    }

    public Optional<TourBookingResponse> rejectPendingById(Long bookingId, Long reviewerId, String reason){
        String sql = """
                update public.tour_bookings
                set status = 'rejected',
                    reviewed_by = :reviewerId,
                    reviewed_at = statement_timestamp(),
                    rejection_reason = :reason
                where id = :bookingId and status = 'pending'
                returning id, departure_id, user_id,traveler_count, status, created_at
                """;

        return jdbcClient.sql(sql)
                .param("bookingId",bookingId)
                .param("reviewerId", reviewerId)
                .param("reason",reason)
                .query(TourBookingResponse.class)
                .optional();
    }


}
