package com.tourpilot.repository;

import com.tourpilot.dto.UpdateTourRouteRequest;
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

    public TourRouteResponse create(CreateTourRouteRequest request) {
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
                .param("name", request.name().strip())
                .param("destination", request.destination().strip())
                .param("days", request.days())
                .query(TourRouteResponse.class)
                .single();
    }

    public Optional<TourRouteResponse> update(
            Long id,
            UpdateTourRouteRequest request
    ) {
        String sql = """
                update public.tour_routes
                set name = :name,
                    destination = :destination,
                    days = :days
                where id = :id
                returning id, name, destination, days
                """;
        return jdbcClient.sql(sql)
                .param("id", id)
                .param("name", request.name().strip())
                .param("destination", request.destination().strip())
                .param("days", request.days())
                .query(TourRouteResponse.class)
                .optional();
    }


    public boolean deleteById(Long id) {
        String sql = """
                delete from public.tour_routes
                where id = :id
                """;

        int affectedRows = jdbcClient.sql(sql)
                .param("id", id)
                .update();
        return affectedRows > 0;
    }


    public List<TourRouteResponse> findPage(int page, int size) {
        long offset = (page - 1L) * size;
        String sql = """
                select id, name, destination, days
                from public.tour_routes
                order by id
                limit :size
                offset :offset
                """;

        return jdbcClient.sql(sql)
                .param("size", size)
                .param("offset", offset)
                .query(TourRouteResponse.class)
                .list();
    }

    public long countAll() {
        String sql = """
                select count(*)
                from public.tour_routes
                """;

        return jdbcClient.sql(sql)
                .query(Long.class)
                .single();
    }


    public List<TourRouteResponse> findPageByDestination(
            String destination,
            int page,
            int size
    ){
        long offset = (page - 1L) * size;
        String sql = """
                select id, name, destination, days
                from public.tour_routes
                where destination = :destination
                order by id
                limit :size
                offset :offset
                """;

        return jdbcClient.sql(sql)
                .param("destination", destination)
                .param("size",size)
                .param("offset", offset)
                .query(TourRouteResponse.class)
                .list();
    }


    public long countByDestination(String destination){
        String sql = """
                select count(*)
                from public.tour_routes
                where destination = :destination
                """;

        return jdbcClient.sql(sql)
                .param("destination", destination)
                .query(Long.class)
                .single();
    }

}
