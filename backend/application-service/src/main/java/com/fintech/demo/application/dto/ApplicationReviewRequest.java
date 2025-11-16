package com.fintech.demo.application.dto;

import com.fintech.demo.application.entity.ApplicationStatus;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ApplicationReviewRequest {
    
    @NotNull(message = "Status is required")
    private ApplicationStatus status;
    
    private String reviewNotes;
    private String notes;
    private BigDecimal approvedAmount;
    
    // Convenience getter for backwards compatibility
    public String getNotes() {
        return notes != null ? notes : reviewNotes;
    }
}
