
package com.trackease.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                CookieCsrfTokenRepository.withHttpOnlyFalse()
                        )
                        .csrfTokenRequestHandler(
                                new CsrfTokenRequestAttributeHandler()
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/csrf"
                        ).permitAll()

                        // Public frontend
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/styles.css",
                                "/app.js"
                        ).permitAll()

                        // Admin pages
                        .requestMatchers(
                                "/admin.html",
                                "/admin.css",
                                "/admin.js"
                        ).hasRole("ADMIN")

                        // Delivery personnel pages
                        .requestMatchers(
                                "/delivery.html",
                                "/delivery.css",
                                "/delivery.js"
                        ).hasRole("DELIVERY_PERSON")

                        // Admin-only shipment management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/shipments"
                        ).hasRole("ADMIN")

                        // Delivery personnel assigned shipments
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/assigned"
                        ).hasRole("DELIVERY_PERSON")

                        // Public shipment tracking and location history
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/**"
                        ).permitAll()

                        // Only delivery personnel can update GPS locations
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/shipments/*/location"
                        ).hasRole("DELIVERY_PERSON")

                        // Admin and assigned delivery personnel can update status
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/shipments/*/status"
                        ).hasAnyRole("ADMIN", "DELIVERY_PERSON")

                        // Deny everything else
                        .anyRequest().denyAll()
                )

                .formLogin(Customizer.withDefaults())

                .logout(Customizer.withDefaults())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                );

        return http.build();
    }
}
