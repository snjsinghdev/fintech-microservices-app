package com.fintech.demo.application.service;

import com.fintech.demo.application.dto.*;
import com.fintech.demo.application.entity.ApplicationStatus;
import com.fintech.demo.application.entity.CreditCardApplication;
import com.fintech.demo.application.event.ApplicationEvent;
import com.fintech.demo.application.exception.ApplicationNotFoundException;
import com.fintech.demo.application.exception.UnauthorizedAccessException;
import com.fintech.demo.application.repository.CreditCardApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditCardApplicationService {
    
    private final CreditCardApplicationRepository repository;
    private final RabbitTemplate rabbitTemplate;
    
    @Transactional
    public ApplicationResponse submitApplication(CreditCardApplicationRequest request, Long userId) {
        log.info("Submitting credit card application for user: {}", userId);
        
        // Check if user has a pending application
        if (repository.existsByUserIdAndStatus(userId, ApplicationStatus.PENDING)) {
            throw new IllegalStateException("You already have a pending credit card application");
        }
        
        CreditCardApplication application = new CreditCardApplication();
        
        // Set user and status
        application.setUserId(userId);
        application.setStatus(ApplicationStatus.PENDING);
        application.setApplicationNumber(generateApplicationNumber());
        
        // Personal Information
        application.setApplicantName(request.getApplicantName());
        application.setFirstName(request.getFirstName());
        application.setLastName(request.getLastName());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhoneNumber()); // BaseApplication field
        application.setSsn(request.getSsn());
        
        // BaseApplication required fields
        application.setApplicantName(request.getFirstName() + " " + request.getLastName());
        application.setRequestedAmount(request.getRequestedCreditLimit()); // Use credit limit as requested amount
        
        // Address Information
        application.setStreetAddress(request.getStreetAddress());
        application.setCity(request.getCity());
        application.setState(request.getState());
        application.setZipCode(request.getZipCode());
        
        // Employment Information
        application.setEmploymentStatus(request.getEmploymentStatus());
        application.setEmployerName(request.getEmployerName());
        application.setJobTitle(request.getJobTitle());
        application.setYearsAtJob(request.getYearsAtJob());
        application.setAnnualIncome(request.getAnnualIncome());
        
        // Financial Information
        application.setCreditScore(request.getCreditScore());
        application.setMonthlyHousingPayment(request.getMonthlyHousingPayment());
        application.setOtherMonthlyDebtPayments(request.getOtherMonthlyDebtPayments());
        application.setHasBankruptcy(request.getHasBankruptcy());
        application.setHasForeclosure(request.getHasForeclosure());
        
        // Credit Card Specific Information
        application.setCardType(request.getCardType());
        application.setRequestedCreditLimit(request.getRequestedCreditLimit());
        application.setHasBalanceTransfer(request.getHasBalanceTransfer());
        application.setBalanceTransferAmount(request.getBalanceTransferAmount());
        application.setHasAuthorizedUsers(request.getHasAuthorizedUsers());
        application.setNumberOfAuthorizedUsers(request.getNumberOfAuthorizedUsers());
        
        // Timestamps
        application.setSubmittedAt(LocalDateTime.now());
        
        CreditCardApplication savedApplication = repository.save(application);
        
        // Publish application submitted event
        publishApplicationEvent(savedApplication, "CREDIT_CARD_SUBMITTED");
        
        log.info("Credit card application submitted successfully: {}", savedApplication.getApplicationNumber());
        
        return mapToResponse(savedApplication);
    }
    
    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long applicationId, Long userId, boolean isAdmin) {
        CreditCardApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with id: " + applicationId));
        
        // Check authorization
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to view this application");
        }
        
        return mapToResponse(application);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getUserApplications(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "submittedAt"));
        return repository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getAllApplications(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        if (status != null && !status.isEmpty()) {
            ApplicationStatus appStatus = ApplicationStatus.valueOf(status.toUpperCase());
            return repository.findByStatus(appStatus, pageable)
                    .map(this::mapToResponse);
        }
        
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional
    public ApplicationResponse reviewApplication(Long applicationId, ApplicationReviewRequest request, Long reviewerId) {
        CreditCardApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with id: " + applicationId));
        
        if (ApplicationStatus.APPROVED.equals(application.getStatus()) || ApplicationStatus.REJECTED.equals(application.getStatus())) {
            throw new IllegalStateException("Application has already been reviewed");
        }
        
        application.setStatus(request.getStatus());
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewNotes(request.getNotes());
        
        if (ApplicationStatus.APPROVED.equals(request.getStatus())) {
            application.setApprovedCreditLimit(request.getApprovedAmount());
        }
        
        CreditCardApplication updatedApplication = repository.save(application);
        
        // Publish application reviewed event
        publishApplicationEvent(updatedApplication, "CREDIT_CARD_" + request.getStatus());
        
        log.info("Credit card application {} reviewed: {}", applicationId, request.getStatus());
        
        return mapToResponse(updatedApplication);
    }
    
    @Transactional
    public void withdrawApplication(Long applicationId, Long userId, boolean isAdmin) {
        CreditCardApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with id: " + applicationId));
        
        // Check authorization
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to withdraw this application");
        }
        
        if (ApplicationStatus.APPROVED.equals(application.getStatus()) || ApplicationStatus.REJECTED.equals(application.getStatus())) {
            throw new IllegalStateException("Cannot withdraw an application that has been " + application.getStatus().toString().toLowerCase());
        }
        
        application.setStatus(ApplicationStatus.WITHDRAWN);
        repository.save(application);
        
        // Publish application withdrawn event
        publishApplicationEvent(application, "CREDIT_CARD_WITHDRAWN");
        
        log.info("Credit card application {} withdrawn", applicationId);
    }
    
    private String generateApplicationNumber() {
        return "CCD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private void publishApplicationEvent(CreditCardApplication application, String eventType) {
        ApplicationEvent event = ApplicationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .applicationId(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .applicationType("CREDIT_CARD")
                .userId(application.getUserId())
                .status(application.getStatus())
                .timestamp(LocalDateTime.now())
                .build();
        
        rabbitTemplate.convertAndSend("application.exchange", "application.event", event);
        log.debug("Published event: {}", eventType);
    }
    
    private ApplicationResponse mapToResponse(CreditCardApplication application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .applicationType("CREDIT_CARD")
                .applicantName(application.getApplicantName())
                .phone(application.getPhone())
                .status(application.getStatus())
                .requestedAmount(application.getRequestedCreditLimit())
                .approvedAmount(application.getApprovedCreditLimit())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .reviewNotes(application.getReviewNotes())
                .build();
    }
}
