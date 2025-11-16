package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFieldRequest {
    
    private String fieldLabel;
    
    private Integer displayOrder;
    
    private Boolean isRequired;
    
    private Boolean isConditional;
    
    private String defaultValue;
    
    private String placeholder;
    
    private String helpText;
    
    private Map<String, Object> validationRules;
    
    private Map<String, Object> fieldOptions;
    
    private Map<String, Object> templateOptions;
    
    private Map<String, Object> expressionProperties;
}
