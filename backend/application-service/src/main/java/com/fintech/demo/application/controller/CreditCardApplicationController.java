package com.fintech.demo.application.controller;

import com.fintech.demo.application.dto.CreditCardApplicationRequest;
import com.fintech.demo.application.dto.ApplicationResponse;
import com.fintech.demo.application.service.CreditCardApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Credit Card Application Controller
 */
@RestController
@RequestMapping("/applications/credit-card")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class CreditCardApplicationController {
    
    private final CreditCardApplicationService service;
    
    @PostMapping
    public ResponseEntity<ApplicationResponse> submitApplication(
            @Valid @RequestBody CreditCardApplicationRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        
        log.info("New credit card application from user: {}", userId);
        ApplicationResponse response = service.submitApplication(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        
        ApplicationResponse response = service.getApplication(id, userId, false);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> getUserApplications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<ApplicationResponse> applications = service.getUserApplications(userId, page, size);
        return ResponseEntity.ok(applications);
    }
}
