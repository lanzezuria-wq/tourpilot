package com.tourpilot.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;
import java.util.Locale;

public class TourUserPrincipal extends User {
    private final Long userId;

    public TourUserPrincipal(Long userId, String username, String passwordHash, String accountRole){
        super(username, passwordHash, List.of(new SimpleGrantedAuthority("ROLE_" +
                accountRole.toUpperCase(Locale.ROOT))));

        this.userId = userId;
    }

    public Long getUserId(){
        return userId;
    }


}
