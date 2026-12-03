package com.tourpilot.config;

import com.tourpilot.repository.TourUserCredentials;
import com.tourpilot.repository.TourUserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;



@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(TourUserRepository repository){
        return username ->{
            TourUserCredentials account = repository.findCredentialsByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("用户不存在或未设密码"));

            return User.withUsername(account.username())
                    .password(account.passwordHash())
                    .roles("USER")
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http.securityMatcher("/login","/logout")
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .formLogin(from -> from.defaultSuccessUrl("/api/hello",true));

        return http.build();
    }

}
