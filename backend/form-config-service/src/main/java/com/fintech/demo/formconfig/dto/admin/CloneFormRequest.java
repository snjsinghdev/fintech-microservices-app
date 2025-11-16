package com.fintech.demo.formconfig.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CloneFormRequest {
    
    @NotBlank(message = "New form type is required")
    private String newFormType;
    
    private String newFormName;
    
    private boolean includeRoutes = true;
    
    private boolean includeRules = true;
}
