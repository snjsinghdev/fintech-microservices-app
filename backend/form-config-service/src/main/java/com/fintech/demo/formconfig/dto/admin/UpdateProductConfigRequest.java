package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductConfigRequest {
    
    private String productName;
    
    private Long formId;
    
    private Boolean isActive;
    
    private Map<String, Object> configSettings;
}
