package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.model.ConditionalRule;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRuleRequest {
    
    @NotBlank(message = "Source field key is required")
    private String sourceFieldKey;
    
    @NotNull(message = "Operator is required")
    private ConditionalRule.ConditionOperator operator;
    
    private String comparisonValue;
    
    @NotNull(message = "Action is required")
    private ConditionalRule.RuleAction action;
    
    private Integer priority = 0;
}
