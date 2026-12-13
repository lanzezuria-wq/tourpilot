package com.tourpilot.config;

import com.tourpilot.repository.TourUserCredentials;
import com.tourpilot.repository.TourUserRepository;
import com.tourpilot.security.TourUserPrincipal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;


@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(TourUserRepository repository) {
        return username -> {
            TourUserCredentials account = repository.findCredentialsByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("用户不存在或未设密码"));

            return new TourUserPrincipal(
                    account.id(),
                    account.username(),
                    account.passwordHash(),
                    account.accountRole()
            );
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String bookingPath = "/api/tour-departures/*/bookings";
        String myBookingsPath = "/api/tour-bookings/me";
        String cancelBookingPath = "/api/tour-bookings/*/cancel";
        String pendingBookingsPath = "/api/operator/tour-bookings/pending";
        String approveBookingPath = "/api/operator/tour-bookings/*/approve";
        String rejectBookingPath = "/api/operator/tour-bookings/*/reject";
        PathPatternRequestMatcher.Builder paths = PathPatternRequestMatcher.withDefaults();

        http.securityMatcher("/login", "/logout", bookingPath, myBookingsPath,cancelBookingPath,
                        pendingBookingsPath,approveBookingPath,rejectBookingPath )
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/login", "/logout").permitAll()
                        .requestMatchers(pendingBookingsPath, approveBookingPath,rejectBookingPath).hasRole("OPERATOR")
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                new OrRequestMatcher(
                                        paths.matcher(bookingPath),
                                        paths.matcher(myBookingsPath),
                                        paths.matcher(cancelBookingPath),
                                        paths.matcher(pendingBookingsPath),
                                        paths.matcher(approveBookingPath),
                                        paths.matcher(rejectBookingPath)

                                )
                        ))

                .formLogin(from -> from.defaultSuccessUrl("/api/hello", true));

        return http.build();
    }

}
