package com.tourpilot.repository;

public record TourUserCredentials(Long id, String username, String passwordHash, String accountRole) {
}
