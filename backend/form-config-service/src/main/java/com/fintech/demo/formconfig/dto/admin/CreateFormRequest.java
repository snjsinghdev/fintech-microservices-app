package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFormRequest {
    
    @NotBlank(message = "Form type is required")
    private String formType;
    
    @NotBlank(message = "Form name is required")
    private String formName;
    
    private String description;
    
    private String category;
    
    private Boolean isMultiPage = true;
    
    private Boolean allowSaveProgress = true;
    
    private Boolean requiresAuthentication = true;
    
    private Map<String, Object> metadata;
}
