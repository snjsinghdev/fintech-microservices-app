package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePageRequest {
    
    @NotBlank(message = "Page key is required")
    private String pageKey;
    
    @NotBlank(message = "Page title is required")
    private String pageTitle;
    
    private String pageDescription;
    
    @NotNull(message = "Sequence is required")
    private Integer sequence;
    
    private Boolean isConditional = false;
    
    private Map<String, Object> validationRules;
}
