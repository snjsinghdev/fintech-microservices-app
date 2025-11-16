package com.fintech.demo.application.service;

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
    private String eventType;
    private Long applicationId;
    private String applicationNumber;
    private String applicationType;
    private Long userId;
    private String status;
    private Long reviewedBy;
    private LocalDateTime timestamp;
}
