package com.app.reco.reco_be.util;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {


    //Password encoder bean used by UserService to hash passwords and verify login
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                //disable CSRF protection for simplicity
                .csrf(csrf -> csrf.disable())

                // Define authorization rules for incoming HTTP requests.
                .authorizeHttpRequests(auth -> auth

                        //Public endpoints: registration & login do NOT require any authentication.
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().permitAll()   //everything is public
                );

        return http.build();
    }
}
