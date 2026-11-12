package com.tourpilot.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import com.tourpilot.dto.TourRouteResponse;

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
}
