package com.tourpilot.repository;


import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TourUserRepository {
    private final JdbcClient jdbcClient;

    public TourUserRepository(JdbcClient jdbcClient){
        this.jdbcClient = jdbcClient;
    }

    public Optional<TourUserCredentials> findCredentialsByUsername(String username){
        String sql = """
                select id, username, password_hash, account_role
                from public.tour_users
                where username = :username
                    and password_hash is not null
                """;
        return jdbcClient.sql(sql)
                .param("username",username)
                .query(TourUserCredentials.class)
                .optional();
    }
}
