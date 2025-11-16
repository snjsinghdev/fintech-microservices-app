package com.fintech.demo.application.service;

import com.fintech.demo.application.dto.*;
import com.fintech.demo.application.entity.ApplicationStatus;
import com.fintech.demo.application.entity.HomeEquityApplication;
import com.fintech.demo.application.event.ApplicationEvent;
import com.fintech.demo.application.exception.ApplicationNotFoundException;
import com.fintech.demo.application.exception.UnauthorizedAccessException;
import com.fintech.demo.application.repository.HomeEquityApplicationRepository;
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
public class HomeEquityApplicationService {
    
    private final HomeEquityApplicationRepository repository;
    private final RabbitTemplate rabbitTemplate;
    
    @Transactional
    public ApplicationResponse submitApplication(HomeEquityApplicationRequest request, Long userId) {
        log.info("Submitting home equity application for user: {}", userId);
        
        // Check if user has a pending application
        if (repository.existsByUserIdAndStatus(userId, ApplicationStatus.PENDING)) {
            throw new IllegalStateException("You already have a pending home equity application");
        }
        
        HomeEquityApplication application = new HomeEquityApplication();
        
        // Set user and status
        application.setUserId(userId);
        application.setStatus(ApplicationStatus.PENDING);
        application.setApplicationNumber(generateApplicationNumber());
        
        // Personal Information
        application.setApplicantName(request.getApplicantName());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhoneNumber());
        application.setSsn(request.getSsn());
        
        // Address Information
        application.setStreetAddress(request.getStreetAddress());
        application.setCity(request.getCity());
        application.setState(request.getState());
        application.setZipCode(request.getZipCode());
        
        // Employment Information
        application.setEmploymentStatus(request.getEmploymentStatus());
        application.setEmployer(request.getEmployerName());
        application.setOccupation(request.getJobTitle());
        application.setYearsEmployed(request.getYearsAtJob());
        application.setAnnualIncome(request.getAnnualIncome());
        application.setEmploymentYears(request.getYearsAtJob());
        
        // Financial Information
        application.setCreditScore(request.getCreditScore());
        application.setMonthlyHousingPayment(request.getMonthlyHousingPayment());
        application.setOtherMonthlyDebtPayments(request.getOtherMonthlyDebtPayments());
        application.setHasBankruptcy(request.getHasBankruptcy());
        application.setHasForeclosure(request.getHasForeclosure());
        
        // Home Equity Specific Information
        application.setRequestedAmount(request.getRequestedAmount());
        application.setLoanPurpose(request.getLoanPurpose());
        application.setLoanTermMonths(request.getLoanTerm());
        application.setPropertyAddress(request.getPropertyAddress());
        application.setPropertyCity(request.getPropertyCity());
        application.setPropertyState(request.getPropertyState());
        application.setPropertyZipCode(request.getPropertyZipCode());
        application.setPropertyValue(request.getPropertyValue());
        application.setPropertyType(request.getPropertyType());
        application.setYearPurchased(request.getYearPurchased());
        application.setPurchasePrice(request.getPurchasePrice());
        application.setFirstMortgageBalance(request.getFirstMortgageBalance());
        application.setFirstMortgagePayment(request.getFirstMortgagePayment());
        application.setFirstMortgageLender(request.getFirstMortgageLender());
        application.setCurrentMortgageBalance(request.getFirstMortgageBalance());
        application.setHasSecondMortgage(request.getHasSecondMortgage());
        application.setSecondMortgageBalance(request.getSecondMortgageBalance());
        application.setSecondMortgagePayment(request.getSecondMortgagePayment());
        
        // Timestamps
        application.setSubmittedAt(LocalDateTime.now());
        
        HomeEquityApplication savedApplication = repository.save(application);
        
        // Publish application submitted event
        publishApplicationEvent(savedApplication, "HOME_EQUITY_SUBMITTED");
        
        log.info("Home equity application submitted successfully: {}", savedApplication.getApplicationNumber());
        
        return mapToResponse(savedApplication);
    }
    
    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long applicationId, Long userId, boolean isAdmin) {
        HomeEquityApplication application = repository.findById(applicationId)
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
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "submittedAt"));
        
        if (status != null && !status.isEmpty()) {
            ApplicationStatus applicationStatus = ApplicationStatus.valueOf(status);
            return repository.findByStatus(applicationStatus, pageable)
                    .map(this::mapToResponse);
        }
        
        return repository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    @Transactional
    public ApplicationResponse reviewApplication(Long applicationId, ApplicationReviewRequest request, Long reviewerId) {
        HomeEquityApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with id: " + applicationId));
        
        if (ApplicationStatus.APPROVED.equals(application.getStatus()) || ApplicationStatus.REJECTED.equals(application.getStatus())) {
            throw new IllegalStateException("Application has already been reviewed");
        }
        
        application.setStatus(request.getStatus());
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewNotes(request.getNotes());
        
        if (ApplicationStatus.APPROVED.equals(request.getStatus())) {
            application.setInterestRate(request.getApprovedAmount() != null ? 
                BigDecimal.valueOf(4.5) : application.getInterestRate());
        }
        
        HomeEquityApplication updatedApplication = repository.save(application);
        
        // Publish application reviewed event
        publishApplicationEvent(updatedApplication, "HOME_EQUITY_" + request.getStatus());
        
        log.info("Home equity application {} reviewed: {}", applicationId, request.getStatus());
        
        return mapToResponse(updatedApplication);
    }
    
    @Transactional
    public void withdrawApplication(Long applicationId, Long userId, boolean isAdmin) {
        HomeEquityApplication application = repository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with id: " + applicationId));
        
        // Check authorization
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to withdraw this application");
        }
        
        if (ApplicationStatus.APPROVED.equals(application.getStatus()) || ApplicationStatus.REJECTED.equals(application.getStatus())) {
            throw new IllegalStateException("Cannot withdraw an application that has been " + application.getStatus().name().toLowerCase());
        }
        
        application.setStatus(ApplicationStatus.WITHDRAWN);
        repository.save(application);
        
        // Publish application withdrawn event
        publishApplicationEvent(application, "HOME_EQUITY_WITHDRAWN");
        
        log.info("Home equity application {} withdrawn", applicationId);
    }
    
    private String generateApplicationNumber() {
        return "HEQ-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private void publishApplicationEvent(HomeEquityApplication application, String eventType) {
        ApplicationEvent event = ApplicationEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .applicationId(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .applicationType("HOME_EQUITY")
                .userId(application.getUserId())
                .status(application.getStatus())
                .timestamp(LocalDateTime.now())
                .build();
        
        rabbitTemplate.convertAndSend("application.exchange", "application.event", event);
        log.debug("Published event: {}", eventType);
    }
    
    private ApplicationResponse mapToResponse(HomeEquityApplication application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .applicationType("HOME_EQUITY")
                .applicantName(application.getApplicantName())
                .email(application.getEmail())
                .phone(application.getPhone())
                .status(application.getStatus())
                .requestedAmount(application.getRequestedAmount())
                .creditScore(application.getCreditScore())
                .reviewNotes(application.getReviewNotes())
                .reviewedBy(application.getReviewedBy())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
