package com.fintech.demo.application.service;

import com.fintech.demo.application.dto.ApplicationResponse;
import com.fintech.demo.application.dto.ApplicationReviewRequest;
import com.fintech.demo.application.dto.VehicleLoanApplicationRequest;
import com.fintech.demo.application.entity.ApplicationStatus;
import com.fintech.demo.application.entity.VehicleLoanApplication;
import com.fintech.demo.application.exception.ApplicationNotFoundException;
import com.fintech.demo.application.exception.UnauthorizedAccessException;
import com.fintech.demo.application.repository.VehicleLoanApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleLoanApplicationService {
    
    private final VehicleLoanApplicationRepository repository;
    private final RabbitTemplate rabbitTemplate;
    
    private static final String APPLICATION_EXCHANGE = "application.exchange";
    private static final String APPLICATION_SUBMITTED_ROUTING_KEY = "application.submitted";
    private static final String APPLICATION_REVIEWED_ROUTING_KEY = "application.reviewed";
    
    @Transactional
    public ApplicationResponse submitApplication(VehicleLoanApplicationRequest request, Long userId) {
        log.info("Submitting vehicle loan application for user: {}", userId);
        
        if (repository.existsByUserIdAndStatus(userId, ApplicationStatus.PENDING)) {
            throw new IllegalStateException("You already have a pending vehicle loan application");
        }
        
        VehicleLoanApplication application = new VehicleLoanApplication();
        application.setApplicationNumber(generateApplicationNumber());
        application.setUserId(userId);
        application.setStatus(ApplicationStatus.PENDING);
        
        // Personal information
        application.setFirstName(request.getFirstName());
        application.setLastName(request.getLastName());
        application.setMiddleName(request.getMiddleName());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setSsn(request.getSsn());
        application.setEmail(request.getEmail());
        application.setPhone(request.getPhoneNumber());
        
        // Address
        application.setStreetAddress(request.getStreetAddress());
        application.setCity(request.getCity());
        application.setState(request.getState());
        application.setZipCode(request.getZipCode());
        application.setCountry(request.getCountry());
        application.setResidenceType(request.getResidenceType());
        application.setYearsAtAddress(request.getYearsAtAddress());
        application.setMonthsAtAddress(request.getMonthsAtAddress());
        
        // BaseApplication required fields
        application.setApplicantName(request.getFirstName() + " " + request.getLastName());
        application.setPhone(request.getPhoneNumber());
        application.setRequestedAmount(request.getLoanAmount());
        application.setEmail(request.getEmail());
        
        // Financial information
        application.setEmploymentStatus(request.getEmploymentStatus());
        application.setEmployer(request.getEmployer());
        application.setOccupation(request.getOccupation());
        application.setYearsEmployed(request.getYearsEmployed());
        application.setMonthsEmployed(request.getMonthsEmployed());
        application.setAnnualIncome(request.getAnnualIncome());
        
        // Vehicle information
        application.setVehicleType(request.getVehicleType());
        application.setVehicleYear(request.getVehicleYear());
        application.setVehicleMake(request.getVehicleMake());
        application.setVehicleModel(request.getVehicleModel());
        application.setVehicleVIN(request.getVehicleVIN());
        application.setVehicleCondition(request.getVehicleCondition());
        application.setVehiclePrice(request.getVehiclePrice());
        application.setDownPayment(request.getDownPayment());
        application.setLoanAmount(request.getLoanAmount());
        application.setTermMonths(request.getTermMonths());
        
        // Trade-in
        application.setHasTradeIn(request.getHasTradeIn());
        application.setTradeInYear(request.getTradeInYear());
        application.setTradeInMake(request.getTradeInMake());
        application.setTradeInModel(request.getTradeInModel());
        application.setTradeInVIN(request.getTradeInVIN());
        application.setTradeInValue(request.getTradeInValue());
        application.setTradeInPayoffAmount(request.getTradeInPayoffAmount());
        
        // Co-applicant
        application.setHasCoApplicant(request.getHasCoApplicant());
        application.setCoApplicantFirstName(request.getCoApplicantFirstName());
        application.setCoApplicantLastName(request.getCoApplicantLastName());
        application.setCoApplicantSSN(request.getCoApplicantSSN());
        application.setCoApplicantDateOfBirth(request.getCoApplicantDateOfBirth());
        application.setCoApplicantAnnualIncome(request.getCoApplicantAnnualIncome());
        
        VehicleLoanApplication savedApplication = repository.save(application);
        log.info("Vehicle loan application created with ID: {} and number: {}", 
                 savedApplication.getId(), savedApplication.getApplicationNumber());
        
        publishApplicationSubmittedEvent(savedApplication);
        
        return mapToResponse(savedApplication);
    }
    
    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long id, Long userId, boolean isAdmin) {
        log.info("Fetching vehicle loan application: {} for user: {}", id, userId);
        
        VehicleLoanApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to view this application");
        }
        
        return mapToResponse(application);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getUserApplications(Long userId, Pageable pageable) {
        log.info("Fetching vehicle loan applications for user: {}", userId);
        return repository.findByUserId(userId, pageable).map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getAllApplications(ApplicationStatus status, Pageable pageable) {
        log.info("Fetching all vehicle loan applications with status: {}", status);
        
        if (status != null) {
            return repository.findByStatus(status, pageable).map(this::mapToResponse);
        }
        return repository.findAll(pageable).map(this::mapToResponse);
    }
    
    @Transactional
    public ApplicationResponse reviewApplication(Long id, ApplicationReviewRequest request, Long reviewerId) {
        log.info("Reviewing vehicle loan application: {} by reviewer: {}", id, reviewerId);
        
        VehicleLoanApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        if (application.getStatus() == ApplicationStatus.COMPLETED || 
            application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalStateException("Cannot review a " + application.getStatus() + " application");
        }
        
        application.setStatus(request.getStatus());
        application.setReviewNotes(request.getReviewNotes());
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(LocalDateTime.now());
        
        VehicleLoanApplication updatedApplication = repository.save(application);
        log.info("Vehicle loan application {} reviewed with status: {}", id, request.getStatus());
        
        publishApplicationReviewedEvent(updatedApplication);
        
        return mapToResponse(updatedApplication);
    }
    
    @Transactional
    public void withdrawApplication(Long id, Long userId, boolean isAdmin) {
        log.info("Withdrawing vehicle loan application: {} by user: {}", id, userId);
        
        VehicleLoanApplication application = repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + id));
        
        if (!isAdmin && !application.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to withdraw this application");
        }
        
        if (application.getStatus() != ApplicationStatus.PENDING && 
            application.getStatus() != ApplicationStatus.UNDER_REVIEW &&
            application.getStatus() != ApplicationStatus.ADDITIONAL_INFO_REQUIRED) {
            throw new IllegalStateException("Cannot withdraw application with status: " + application.getStatus());
        }
        
        application.setStatus(ApplicationStatus.WITHDRAWN);
        repository.save(application);
        
        log.info("Vehicle loan application {} withdrawn successfully", id);
    }
    
    private String generateApplicationNumber() {
        return "VHL-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private ApplicationResponse mapToResponse(VehicleLoanApplication application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setApplicationNumber(application.getApplicationNumber());
        response.setApplicationType("VEHICLE_LOAN");
        response.setStatus(application.getStatus());
        response.setCreatedAt(application.getCreatedAt());
        response.setUpdatedAt(application.getUpdatedAt());
        response.setReviewedBy(application.getReviewedBy());
        response.setReviewedAt(application.getReviewedAt());
        response.setReviewNotes(application.getReviewNotes());
        response.setApplicationData(application);
        return response;
    }
    
    private void publishApplicationSubmittedEvent(VehicleLoanApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .eventType("APPLICATION_SUBMITTED")
                    .applicationId(application.getId())
                    .applicationNumber(application.getApplicationNumber())
                    .applicationType("VEHICLE_LOAN")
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
    
    private void publishApplicationReviewedEvent(VehicleLoanApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .eventType("APPLICATION_REVIEWED")
                    .applicationId(application.getId())
                    .applicationNumber(application.getApplicationNumber())
                    .applicationType("VEHICLE_LOAN")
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
