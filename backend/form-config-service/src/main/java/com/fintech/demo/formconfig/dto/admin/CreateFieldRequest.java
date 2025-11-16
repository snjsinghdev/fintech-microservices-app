package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFieldRequest {
    
    @NotBlank(message = "Field key is required")
    private String fieldKey;
    
    @NotBlank(message = "Field label is required")
    private String fieldLabel;
    
    @NotBlank(message = "Field type is required")
    private String fieldType;
    
    private String inputType;
    
    private Integer displayOrder;
    
    private Boolean isRequired = false;
    
    private Boolean isConditional = false;
    
    private String defaultValue;
    
    private String placeholder;
    
    private String helpText;
    
    private Map<String, Object> validationRules;
    
    private Map<String, Object> fieldOptions;
    
    private Map<String, Object> templateOptions;
    
    private Map<String, Object> expressionProperties;
}
