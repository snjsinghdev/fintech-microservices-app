package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.model.ConditionalRule;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRuleRequest {
    
    private String sourceFieldKey;
    
    private ConditionalRule.ConditionOperator operator;
    
    private String comparisonValue;
    
    private ConditionalRule.RuleAction action;
    
    private Integer priority;
}
