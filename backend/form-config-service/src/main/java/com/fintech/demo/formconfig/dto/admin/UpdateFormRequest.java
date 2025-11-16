package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFormRequest {
    
    private String formName;
    
    private String description;
    
    private Boolean allowSaveProgress;
    
    private Boolean requiresAuthentication;
    
    private Map<String, Object> metadata;
}
