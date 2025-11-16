package com.fintech.demo.application.event;

import com.fintech.demo.application.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationEvent implements Serializable {
    private String eventId;
    private Long applicationId;
    private String applicationNumber;
    private String applicationType;
    private String eventType; // SUBMITTED, APPROVED, REJECTED, etc.
    private ApplicationStatus status;
    private Long userId;
    private LocalDateTime timestamp;
}
