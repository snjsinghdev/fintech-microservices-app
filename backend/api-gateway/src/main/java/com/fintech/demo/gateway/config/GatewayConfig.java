package com.fintech.demo.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * Gateway Configuration
 * 
 * Configures rate limiting, circuit breakers, and other gateway features.
 */
@Configuration
public class GatewayConfig {

    /**
     * CORS Configuration
     * Allows requests from the frontend application
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(Arrays.asList("*")); // Allow all origins
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        corsConfig.setAllowedHeaders(Arrays.asList("*"));
        corsConfig.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }

    /**
     * Rate limiting key resolver
     * Uses client IP address as the key for rate limiting
     * 
     * Alternative strategies:
     * - By user ID (from JWT)
     * - By API key
     * - By combination of factors
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Get user ID from JWT if available, otherwise use IP
            String userId = exchange.getRequest()
                    .getHeaders()
                    .getFirst("X-User-Id");
            
            if (userId != null) {
                return Mono.just(userId);
            }
            
            // Fallback to IP address
            String remoteAddr = exchange.getRequest()
                    .getRemoteAddress()
                    .getAddress()
                    .getHostAddress();
            
            return Mono.just(remoteAddr);
        };
    }
}
