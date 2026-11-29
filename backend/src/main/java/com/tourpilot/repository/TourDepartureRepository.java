package com.tourpilot.repository;


import com.tourpilot.dto.TourDepartureResponse;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import com.tourpilot.dto.CreateTourDepartureRequest;
import java.util.List;

@Repository
public class TourDepartureRepository {
    private final JdbcClient jdbcClient;

    public TourDepartureRepository(JdbcClient jdbcClient){
        this.jdbcClient = jdbcClient;
    }
    public List<TourDepartureResponse> findByRouteId(Long routeId){
        String sql = """
                select id, route_id, start_date, end_date,price,capacity,status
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
            insert into public.tour_departures (route_id, start_date, end_date, price, capacity)
            values (:routeId, :startDate, :endDate, :price, :capacity)
            returning id, route_id, start_date, end_date, price, capacity, status
            """;

        return jdbcClient.sql(sql)
                .param("routeId", routeId)
                .param("startDate", request.startDate())
                .param("endDate", request.endDate())
                .param("price", request.price())
                .param("capacity", request.capacity())
                .query(TourDepartureResponse.class)
                .single();
    }

}
