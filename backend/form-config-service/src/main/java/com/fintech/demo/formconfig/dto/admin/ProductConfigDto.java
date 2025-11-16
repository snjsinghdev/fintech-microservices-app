package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductConfigDto {
    
    private Long id;
    private String productCode;
    private String productName;
    private Long formId;
    private String formType;
    private Boolean isActive;
    private Map<String, Object> configSettings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
