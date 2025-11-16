package com.fintech.demo.formconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleDto {
    private Long id;
    private String ruleName;
    private String ruleType;
    private String targetType;
    private Long targetId;
    private String conditionField;
    private String conditionOperator;
    private String conditionValue;
    private String action;
    private Boolean isActive;
}
