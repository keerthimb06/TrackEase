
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

                // CSRF protection for session-based authentication
                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                CookieCsrfTokenRepository.withHttpOnlyFalse()
                        )
                        .csrfTokenRequestHandler(
                                new CsrfTokenRequestAttributeHandler()
                        )
                )

                // Access permissions
                .authorizeHttpRequests(auth -> auth

                        // Public customer registration
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register"
                        ).permitAll()

                        // Public CSRF token endpoint
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/csrf"
                        ).permitAll()

                        // Public customer frontend
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/styles.css",
                                "/app.js"
                        ).permitAll()

                        // Public customer location history
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/*/locations"
                        ).permitAll()

                        // Admin dashboard
                        .requestMatchers(
                                "/admin.html",
                                "/admin.css",
                                "/admin.js"
                        ).hasRole("ADMIN")

                        // Admin shipment access
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/shipments"
                        ).hasRole("ADMIN")

                        // Delivery dashboard
                        .requestMatchers(
                                "/delivery.html",
                                "/delivery.css",
                                "/delivery.js"
                        ).hasRole("DELIVERY_PERSON")

                        // Assigned shipments - delivery personnel only
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/assigned"
                        ).hasRole("DELIVERY_PERSON")

                        // Public individual shipment tracking
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/shipments/*"
                        ).permitAll()

                        // GPS updates - delivery personnel only
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/shipments/*/location"
                        ).hasRole("DELIVERY_PERSON")

                        // Shipment status updates
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/shipments/*/status"
                        ).hasAnyRole("ADMIN", "DELIVERY_PERSON")

                        // Deny all other unconfigured routes
                        .anyRequest().denyAll()
                )

                // Login and logout
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults())

                // Session-based authentication
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                );

        return http.build();
    }
}
