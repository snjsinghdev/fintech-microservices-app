package com.fintech.demo.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Application
 * 
 * This is the single entry point for all client requests.
 * It routes requests to appropriate microservices and provides:
 * - Load balancing
 * - Rate limiting
 * - Circuit breaking
 * - JWT validation
 * - Request/response logging
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
