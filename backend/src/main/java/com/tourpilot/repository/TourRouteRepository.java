package com.tourpilot.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import com.tourpilot.dto.TourRouteResponse;
import com.tourpilot.dto.CreateTourRouteRequest;

import java.util.Optional;
import java.util.List;

@Repository
public class TourRouteRepository {
    private final JdbcClient jdbcClient;

    public TourRouteRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<TourRouteResponse> findAll() {
        String sql = """
                select id,name,destination, days
                from public.tour_routes
                order by id
                """;

        return jdbcClient.sql(sql)
                .query(TourRouteResponse.class)
                .list();
    }

    public List<TourRouteResponse> findByDestination(String destination) {
        String sql = """
                select id,name, destination, days
                from public.tour_routes
                where destination = :destination
                order by id
                """;
        return jdbcClient.sql(sql)
                .param("destination", destination)
                .query(TourRouteResponse.class)
                .list();
    }

    public Optional<TourRouteResponse> findById(Long id) {
        String sql = """
                select id,name,destination, days
                from public.tour_routes
                where id = :id
                """;
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(TourRouteResponse.class)
                .optional();
    }

    public TourRouteResponse create(CreateTourRouteRequest request){
        String sql = """
                insert into public.tour_routes(
                    name,
                    destination,
                    days
                )
                values(
                    :name,
                    :destination,
                    :days
                )
                returning id, name, destination, days
                """;
        return jdbcClient.sql(sql)
                .param("name",request.name().strip())
                .param("destination",request.destination().strip())
                .param("days",request.days())
                .query(TourRouteResponse.class)
                .single();
    }

}
