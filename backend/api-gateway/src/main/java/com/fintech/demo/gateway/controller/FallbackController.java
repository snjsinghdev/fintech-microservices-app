package com.fintech.demo.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback Controller
 * 
 * Provides fallback responses when circuit breakers are open.
 * Returns friendly error messages to clients when services are unavailable.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/transactions")
    public ResponseEntity<Map<String, Object>> transactionServiceFallback() {
        return buildFallbackResponse("Transaction Service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/accounts")
    public ResponseEntity<Map<String, Object>> accountServiceFallback() {
        return buildFallbackResponse("Account Service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> notificationServiceFallback() {
        return buildFallbackResponse("Notification Service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/saga")
    public ResponseEntity<Map<String, Object>> sagaServiceFallback() {
        return buildFallbackResponse("SAGA Orchestrator is temporarily unavailable. Please try again later.");
    }

    /**
     * Build a standardized fallback response
     */
    private ResponseEntity<Map<String, Object>> buildFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("error", "Service Unavailable");
        response.put("message", message);
        response.put("path", "Unknown");
        
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
