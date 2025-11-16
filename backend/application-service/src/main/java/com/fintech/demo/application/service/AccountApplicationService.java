package com.fintech.demo.application.service;

import com.fintech.demo.application.dto.AccountApplicationRequest;
import com.fintech.demo.application.dto.ApplicationResponse;
import com.fintech.demo.application.dto.ApplicationReviewRequest;
import com.fintech.demo.application.entity.AccountApplication;
import com.fintech.demo.application.entity.ApplicationStatus;
import com.fintech.demo.application.exception.ApplicationNotFoundException;
import com.fintech.demo.application.exception.UnauthorizedAccessException;
import com.fintech.demo.application.repository.AccountApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountApplicationService {
    
    private final AccountApplicationRepository repository;
    private final RabbitTemplate rabbitTemplate;
    
    private static final String APPLICATION_EXCHANGE = "application.exchange";
    private static final String APPLICATION_SUBMITTED_ROUTING_KEY = "application.submitted";
    private static final String APPLICATION_REVIEWED_ROUTING_KEY = "application.reviewed";
    
    /**
     * Submit a new account opening application
     */
    @Transactional
    public ApplicationResponse submitApplication(AccountApplicationRequest request, Long userId) {
        log.info("Submitting account application for user: {}", userId);
        
        // Check for existing pending application
        if (repository.existsByUserIdAndStatus(userId, ApplicationStatus.PENDING)) {
            throw new IllegalStateException("You already have a pending account application");
        }
        
        // Create application entity
        AccountApplication application = new AccountApplication();
        application.setApplicationNumber(generateApplicationNumber());
        application.setUserId(userId);
        application.setStatus(ApplicationStatus.PENDING);
        
        // Map BaseApplication fields
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhoneNumber());
        application.setApplicantName(request.getFirstName() + " " + request.getLastName());
        
        // Map personal information
        application.setFirstName(request.getFirstName());
        application.setLastName(request.getLastName());
        application.setMiddleName(request.getMiddleName());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setSsn(request.getSsn());
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhoneNumber());
        
        // Map address
        application.setStreetAddress(request.getStreetAddress());
        application.setCity(request.getCity());
        application.setState(request.getState());
        application.setZipCode(request.getZipCode());
        application.setCountry(request.getCountry());
        application.setResidenceType(request.getResidenceType());
        application.setYearsAtAddress(request.getYearsAtAddress());
        application.setMonthsAtAddress(request.getMonthsAtAddress());
        
        // Map financial information
        application.setEmploymentStatus(request.getEmploymentStatus());
        application.setEmployer(request.getEmployer());
        application.setOccupation(request.getOccupation());
        application.setYearsEmployed(request.getYearsEmployed());
        application.setMonthsEmployed(request.getMonthsEmployed());
        application.setAnnualIncome(request.getAnnualIncome());
        
        // Map account specific fields
        application.setAccountType(request.getAccountType());
        application.setInitialDeposit(request.getInitialDeposit());
        application.setRequestedAmount(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO);
        application.setPurposeOfAccount(request.getPurposeOfAccount());
        application.setIsJointAccount(request.getIsJointAccount());
        application.setJointApplicantFirstName(request.getJointApplicantFirstName());
        application.setJointApplicantLastName(request.getJointApplicantLastName());
        application.setJointApplicantSSN(request.getJointApplicantSSN());
        application.setJointApplicantDateOfBirth(request.getJointApplicantDateOfBirth());
        application.setAdditionalServices(request.getAdditionalServices() != null ? 
            String.join(",", request.getAdditionalServices()) : null);
        application.setPreferredBranch(request.getPreferredBranch());
        application.setReferralCode(request.getReferralCode());
        
        // Save application
        try {
            log.debug("Attempting to save account application for user: {}", userId);
            log.debug("Application data: accountType={}, initialDeposit={}, firstName={}, lastName={}", 
                     application.getAccountType(), application.getInitialDeposit(), 
                     application.getFirstName(), application.getLastName());
            
            AccountApplication savedApplication = repository.save(application);
            log.info("Account application created with ID: {} and number: {}", 
                     savedApplication.getId(), savedApplication.getApplicationNumber());
            
            // Publish event to message queue
            try {
                publishApplicationSubmittedEvent(savedApplication);
                log.debug("Successfully published application submitted event");
            } catch (Exception e) {
                log.error("Failed to publish application event, but application was saved. ID: {}", 
                         savedApplication.getId(), e);
                // Continue - event publishing failure shouldn't fail the application submission
            }
            
            return mapToResponse(savedApplication);
            
        } catch (Exception e) {
            log.error("Failed to save account application for user: {}. Error: {}", 
                     userId, e.getMessage(), e);
            throw new RuntimeException("Failed to submit application: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get application by ID
     */
    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long id, Long userId, boolean isAdmin) {
        log.info("Fetching account application: {} for user: {}", id, userId);
        
        AccountApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        // Check authorization
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to view this application");
        }
        
        return mapToResponse(application);
    }
    
    /**
     * Get all applications for a user
     */
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getUserApplications(Long userId, Pageable pageable) {
        log.info("Fetching applications for user: {}", userId);
        
        return repository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }
    
    /**
     * Get all applications (admin only)
     */
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getAllApplications(ApplicationStatus status, Pageable pageable) {
        log.info("Fetching all applications with status: {}", status);
        
        if (status != null) {
            return repository.findByStatus(status, pageable)
                    .map(this::mapToResponse);
        }
        
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    /**
     * Review application (admin only)
     */
    @Transactional
    public ApplicationResponse reviewApplication(Long id, ApplicationReviewRequest request, Long reviewerId) {
        log.info("Reviewing application: {} by reviewer: {}", id, reviewerId);
        
        AccountApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        // Validate status transition
        if (application.getStatus() == ApplicationStatus.COMPLETED || 
            application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalStateException("Cannot review a " + application.getStatus() + " application");
        }
        
        // Update application
        application.setStatus(request.getStatus());
        application.setReviewNotes(request.getReviewNotes());
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());
        
        AccountApplication updatedApplication = repository.save(application);
        log.info("Application {} reviewed with status: {}", id, request.getStatus());
        
        // Publish review event
        publishApplicationReviewedEvent(updatedApplication);
        
        return mapToResponse(updatedApplication);
    }
    
    /**
     * Withdraw application
     */
    @Transactional
    public void withdrawApplication(Long id, Long userId, boolean isAdmin) {
        log.info("Withdrawing application: {} by user: {}", id, userId);
        
        AccountApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        // Check authorization
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to withdraw this application");
        }
        
        // Can only withdraw pending or under review applications
        if (application.getStatus() != ApplicationStatus.PENDING && 
            application.getStatus() != ApplicationStatus.UNDER_REVIEW &&
            application.getStatus() != ApplicationStatus.ADDITIONAL_INFO_REQUIRED) {
            throw new IllegalStateException("Cannot withdraw application with status: " + application.getStatus());
        }
        
        application.setStatus(ApplicationStatus.WITHDRAWN);
        repository.save(application);
        
        log.info("Application {} withdrawn successfully", id);
    }
    
    /**
     * Get applications requiring review
     */
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getApplicationsRequiringReview(Pageable pageable) {
        log.info("Fetching applications requiring review");
        
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    /**
     * Generate unique application number
     */
    private String generateApplicationNumber() {
        return "ACC-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Map entity to response DTO
     */
    private ApplicationResponse mapToResponse(AccountApplication application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setApplicationNumber(application.getApplicationNumber());
        response.setApplicationType("ACCOUNT_OPENING");
        response.setStatus(application.getStatus());
        response.setCreatedAt(application.getCreatedAt());
        response.setUpdatedAt(application.getUpdatedAt());
        response.setReviewedBy(application.getReviewedBy());
        response.setReviewedAt(application.getReviewedAt());
        response.setReviewNotes(application.getReviewNotes());
        response.setApplicationData(application);
        return response;
    }
    
    /**
     * Publish application submitted event
     */
    private void publishApplicationSubmittedEvent(AccountApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .eventType("APPLICATION_SUBMITTED")
                    .applicationId(application.getId())
                    .applicationNumber(application.getApplicationNumber())
                    .applicationType("ACCOUNT_OPENING")
                    .userId(application.getUserId())
                    .status(application.getStatus().toString())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            rabbitTemplate.convertAndSend(APPLICATION_EXCHANGE, APPLICATION_SUBMITTED_ROUTING_KEY, event);
            log.info("Published application submitted event for: {}", application.getApplicationNumber());
        } catch (Exception e) {
            log.error("Failed to publish application submitted event", e);
        }
    }
    
    /**
     * Publish application reviewed event
     */
    private void publishApplicationReviewedEvent(AccountApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .eventType("APPLICATION_REVIEWED")
                    .applicationId(application.getId())
                    .applicationNumber(application.getApplicationNumber())
                    .applicationType("ACCOUNT_OPENING")
                    .userId(application.getUserId())
                    .status(application.getStatus().toString())
                    .reviewedBy(application.getReviewedBy())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            rabbitTemplate.convertAndSend(APPLICATION_EXCHANGE, APPLICATION_REVIEWED_ROUTING_KEY, event);
            log.info("Published application reviewed event for: {}", application.getApplicationNumber());
        } catch (Exception e) {
            log.error("Failed to publish application reviewed event", e);
        }
    }
}
