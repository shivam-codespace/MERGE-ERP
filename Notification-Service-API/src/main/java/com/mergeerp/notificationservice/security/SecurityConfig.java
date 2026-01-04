package com.mergeerp.notificationservice.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration for JWT-based authentication
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(
                                "/actuator/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        
                        // Internal endpoints (for Feign clients)
                        .requestMatchers("/internal/**").permitAll()
                        
                        // Template management - Admin only
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/templates/**")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/notifications/templates/**")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/notifications/templates/**")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/notifications/templates/**")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN", "TEACHER")
                        
                        // Send notifications - Admin and Teacher
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/send")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/bulk-send")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/schedule")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN", "TEACHER")
                        
                        // Cancel notifications - Admin and Teacher (own notifications)
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/cancel")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN", "TEACHER")
                        
                        // Retry failed notifications - Admin only
                        .requestMatchers(HttpMethod.POST, "/api/v1/notifications/retry-failed")
                            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN")
                        
                        // View notifications - All authenticated users (filtered by role in service)
                        .requestMatchers(HttpMethod.GET, "/api/v1/notifications/**")
                            .authenticated()
                        
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
