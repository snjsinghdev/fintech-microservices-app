package com.fintech.demo.application.controller;

import com.fintech.demo.application.dto.AccountApplicationRequest;
import com.fintech.demo.application.dto.ApplicationResponse;
import com.fintech.demo.application.dto.ApplicationReviewRequest;
import com.fintech.demo.application.entity.ApplicationStatus;
import com.fintech.demo.application.service.AccountApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Account Application Controller
 * Handles account opening applications
 */
@RestController
@RequestMapping("/applications/account")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AccountApplicationController {
    
    private final AccountApplicationService service;
    
    /**
     * Submit new account application
     * POST /applications/account
     */
    @PostMapping
    public ResponseEntity<ApplicationResponse> submitApplication(
            @Valid @RequestBody AccountApplicationRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        
        log.info("New account application from user: {}", userId);
        ApplicationResponse response = service.submitApplication(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Get application by ID
     * GET /applications/account/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        
        ApplicationResponse response = service.getApplication(id, userId, false);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get all applications for user
     * GET /applications/account
     */
    @GetMapping
    public ResponseEntity<Page<ApplicationResponse>> getUserApplications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ApplicationResponse> applications = service.getUserApplications(userId, pageable);
        return ResponseEntity.ok(applications);
    }
    
    /**
     * Get all applications (Admin/Manager only)
     * GET /applications/account/all
     */
    @GetMapping("/all")
    public ResponseEntity<Page<ApplicationResponse>> getAllApplications(
            @RequestHeader("X-User-Role") String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        ApplicationStatus applicationStatus = status != null ? ApplicationStatus.valueOf(status) : null;
        Page<ApplicationResponse> applications = service.getAllApplications(applicationStatus, pageable);
        return ResponseEntity.ok(applications);
    }
    
    /**
     * Review application (Admin only)
     * PUT /applications/account/{id}/review
     */
    @PutMapping("/{id}/review")
    public ResponseEntity<ApplicationResponse> reviewApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long reviewerId,
            @RequestHeader("X-User-Role") String role,
            @RequestBody ApplicationReviewRequest request) {
        
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        ApplicationResponse response = service.reviewApplication(id, request, reviewerId);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Withdraw application
     * DELETE /applications/account/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> withdrawApplication(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        
        service.withdrawApplication(id, userId, false);
        return ResponseEntity.noContent().build();
    }
}
