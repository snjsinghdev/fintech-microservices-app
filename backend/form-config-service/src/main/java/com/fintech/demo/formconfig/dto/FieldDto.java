package com.fintech.demo.formconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldDto {
    private Long id;
    private String fieldKey;
    private String fieldType;
    private String label;
    private String placeholder;
    private String defaultValue;
    private String helpText;
    private Integer sequenceOrder;
    private Boolean required;
    private Boolean readonly;
    private String fieldGroup;
    private Integer columnWidth;
    private Map<String, Object> validationRules;
    private Map<String, Object> fieldOptions;
    private Map<String, Object> props;
}
