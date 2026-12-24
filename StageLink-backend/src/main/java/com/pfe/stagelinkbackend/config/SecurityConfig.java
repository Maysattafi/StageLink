package com.pfe.stagelinkbackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final com.pfe.stagelinkbackend.security.JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(com.pfe.stagelinkbackend.security.JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS configuration for Angular
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // Security rules
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(
                                "/api/auth/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Anyone can browse internship offers
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/offers",
                                "/api/offers/**"
                        ).permitAll()

                        // Only companies and admins can manage offers
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/offers/**"
                        ).hasAnyRole("COMPANY", "ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/offers/**"
                        ).hasAnyRole("COMPANY", "ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/offers/**"
                        ).hasAnyRole("COMPANY", "ADMIN")

                        // Only admins can retrieve all applications
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/applications"
                        ).hasRole("ADMIN")

                        // Students can submit applications
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/applications"
                        ).hasAnyRole("STUDENT", "ADMIN")

                        // Companies can update application status
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/applications/**"
                        ).hasAnyRole("COMPANY", "ADMIN")

                        // Only admins can manage users
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // All remaining endpoints require authentication
                        .anyRequest().authenticated()
                )

                // Read JWT before processing the request
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}