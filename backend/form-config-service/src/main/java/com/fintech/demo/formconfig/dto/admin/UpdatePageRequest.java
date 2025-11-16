package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePageRequest {
    
    private String pageTitle;
    
    private String pageDescription;
    
    private Integer sequence;
    
    private Boolean isConditional;
    
    private Map<String, Object> validationRules;
}
