package com.fintech.demo.application.dto;

import com.fintech.demo.application.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {
    private Long id;
    private String applicationNumber;
    private String applicationType;
    private Long userId;
    private ApplicationStatus status;
    private BigDecimal requestedAmount;
    private BigDecimal approvedAmount;
    private String applicantName;
    private String email;
    private String phone;
    private Integer creditScore;
    private String notes;
    private String rejectionReason;
    private String reviewNotes;
    private Long reviewedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime approvedAt;
    
    // Additional type-specific details
    private Map<String, Object> details;
    private Object applicationData;
}
