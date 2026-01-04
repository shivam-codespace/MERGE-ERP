package com.mergeerp.parentservice.config;

import feign.Logger;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign client configuration
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Configuration
@Slf4j
public class FeignConfig {
    
    /**
     * Feign logger level
     */
    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
    
    /**
     * Request interceptor to add JWT token to Feign requests
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            // Try to get JWT from current request
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String authHeader = attributes.getRequest().getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    requestTemplate.header("Authorization", authHeader);
                    log.debug("Added Authorization header to Feign request");
                }
            }
            
            // Add content type
            requestTemplate.header("Content-Type", "application/json");
        };
    }
    
    /**
     * Custom error decoder for Feign clients
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            log.error("Feign client error: {} - Status: {}", methodKey, response.status());
            return new ErrorDecoder.Default().decode(methodKey, response);
        };
    }
}
