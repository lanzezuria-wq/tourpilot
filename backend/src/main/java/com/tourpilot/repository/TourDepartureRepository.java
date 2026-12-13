package com.tourpilot.repository;


import com.tourpilot.dto.TourDepartureResponse;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import com.tourpilot.dto.CreateTourDepartureRequest;
import java.util.List;
import java.util.Optional;

@Repository
public class TourDepartureRepository {
    private final JdbcClient jdbcClient;

    public TourDepartureRepository(JdbcClient jdbcClient){
        this.jdbcClient = jdbcClient;
    }
    public List<TourDepartureResponse> findBookableByRouteId(Long routeId){
        String sql = """
                select d.id, d.route_id, d.start_date, d.end_date,d.price,d.capacity,d.status,
                    d.review_deadline_at, d.booking_deadline_at
                from public.tour_departures d
                where d.route_id = :routeId
                    and d.status = 'published'
                    and d.start_date > cast(current_timestamp at time zone 'Asia/Shanghai' as date)
                    and d.capacity > coalesce((
                    select sum(b.traveler_count)
                    from public.tour_bookings b
                    where b.departure_id = d.id and b.status = 'approved'
                    ), 0)
                    and (d.booking_deadline_at is null or d.booking_deadline_at > current_timestamp)
                    and (d.review_deadline_at is null or d.review_deadline_at > current_timestamp)
                order by d.start_date, d.id
                """;

        return jdbcClient.sql(sql)
                .param("routeId",routeId)
                .query(TourDepartureResponse.class)
                .list();
    }
    public List<TourDepartureResponse> findByRouteId(Long routeId){
        String sql = """
                select id, route_id, start_date, end_date,price,capacity,status,
                    review_deadline_at, booking_deadline_at
                from public.tour_departures
                where route_id = :routeId
                order by start_date, id
                """;

        return jdbcClient.sql(sql)
                .param("routeId",routeId)
                .query(TourDepartureResponse.class)
                .list();
    }

    public TourDepartureResponse create(Long routeId, CreateTourDepartureRequest request) {
        String sql = """
            insert into public.tour_departures(
                route_id,start_date, end_date, price, capacity,
                review_deadline_at, booking_deadline_at
            )
            values(
                :routeId, :startDate, :endDate, :price, :capacity,
                :reviewDeadlineAt, :bookingDeadlineAt
            )
            returning id, route_id, start_date, end_date,price,capacity, status,
            review_deadline_at,booking_deadline_at
            """;

        return jdbcClient.sql(sql)
                .param("routeId", routeId)
                .param("startDate", request.startDate())
                .param("endDate", request.endDate())
                .param("price", request.price())
                .param("capacity", request.capacity())
                .param("reviewDeadlineAt", request.reviewDeadlineAt())
                .param("bookingDeadlineAt", request.bookingDeadlineAt())
                .query(TourDepartureResponse.class)
                .single();
    }

    public Optional<TourDepartureResponse> publish(Long departureId){
        String sql = """
                update public.tour_departures
                set status = 'published'
                where id = :departureId and status = 'draft'
                returning id, route_id,start_date, end_date, price,capacity,status,
                review_deadline_at, booking_deadline_at
                """;

        return  jdbcClient.sql(sql)
                .param("departureId",departureId)
                .query(TourDepartureResponse.class)
                .optional();
    }

    //团期存在吗?


    public boolean existsById(Long departureId){
        String sql = """
                select exists(
                    select 1 from public.tour_departures where id = :departureId
                )
                """;

        return jdbcClient.sql(sql)
                .param("departureId",departureId)
                .query(Boolean.class)
                .single();
    }


    public Optional<TourDepartureResponse>  reject(Long departureId){
        String sql = """
                update public.tour_departures
                set status = 'rejected'
                where id = :departureId and status = 'draft'
                returning id, route_id, start_date, end_date,price, capacity,status,
                review_deadline_at, booking_deadline_at
                """;
        return jdbcClient.sql(sql)
                .param("departureId", departureId)
                .query(TourDepartureResponse.class)
                .optional();
    }

    public  Optional<Integer> lockCapacityById(Long departureId){
        String sql = """
                select capacity
                from public.tour_departures
                where id = :departureId
                for update
                """;
        return jdbcClient.sql(sql)
                .param("departureId",departureId)
                .query(Integer.class)
                .optional();
    }

}
