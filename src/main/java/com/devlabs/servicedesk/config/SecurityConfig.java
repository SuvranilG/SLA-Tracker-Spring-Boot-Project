package com.devlabs.servicedesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS)
                )

                .formLogin(form -> form.disable())

                .httpBasic(basic -> {})

//                .authorizeHttpRequests(auth -> auth
//
//                        // Public authentication APIs
//                        .requestMatchers(
//                                "/api/auth/signup",
//                                "/api/auth/login"
//                        ).permitAll()
//
//                        // H2 Console
//                        .requestMatchers("/h2-console/**")
//                        .permitAll()
//
//                        // Ticket APIs require authentication
//                        .requestMatchers("/api/tickets/**")
//                        .authenticated()
//
//                        // Block all other requests
//                        .anyRequest().denyAll()
//                );
                .authorizeHttpRequests(auth -> auth

                        // Public authentication APIs
                        .requestMatchers(
                                "/api/auth/signup",
                                "/api/auth/login"
                        ).permitAll()

                        // H2 Console (development only)
                        .requestMatchers("/h2-console/**")
                        .permitAll()

                        // Employee creates tickets
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/tickets"
                        ).hasRole("EMPLOYEE")

                        // Agent claims an unassigned ticket
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/tickets/*/claim"
                        ).hasRole("AGENT")

                        // Manager assigns tickets
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/tickets/*/assign"
                        ).hasRole("MANAGER")

                        // Agent or Manager updates ticket status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/tickets/*/status"
                        ).hasAnyRole("AGENT", "MANAGER")
                        
                        // All authenticated roles can request tickets
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tickets",
                                "/api/tickets/*"
                        ).hasAnyRole(
                                "EMPLOYEE",
                                "AGENT",
                                "MANAGER"
                        )

                        // Block everything else
                        .anyRequest().denyAll()
                );

        return http.build();
    }
}