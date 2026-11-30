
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

                        // Public registration and CSRF
                        .requestMatchers(
                                HttpMethod.POST, "/api/auth/register"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET, "/api/auth/csrf"
                        ).permitAll()

                        // Public customer frontend
                        .requestMatchers(
                                "/", "/index.html", "/styles.css", "/app.js"
                        ).permitAll()

                        // Admin dashboard
                        .requestMatchers(
                                "/admin.html", "/admin.css", "/admin.js"
                        ).hasRole("ADMIN")

                        // Delivery dashboard
                        .requestMatchers(
                                "/delivery.html", "/delivery.css", "/delivery.js"
                        ).hasRole("DELIVERY_PERSON")

                        // Admin shipment access
                        .requestMatchers(
                                HttpMethod.GET, "/api/shipments"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST, "/api/shipments"
                        ).hasRole("ADMIN")

                        // Delivery assigned shipments
                        .requestMatchers(
                                HttpMethod.GET, "/api/shipments/assigned"
                        ).hasRole("DELIVERY_PERSON")

                        // Public individual shipment tracking
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/{trackingNumber}"
                        ).permitAll()

                        // Public shipment location history
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/{trackingNumber}/locations"
                        ).permitAll()

                        // Delivery GPS updates
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/shipments/{trackingNumber}/location"
                        ).hasRole("DELIVERY_PERSON")

                        // Shipment status updates
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/shipments/{trackingNumber}/status"
                        ).hasAnyRole("ADMIN", "DELIVERY_PERSON")

                        // Deny all other routes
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
