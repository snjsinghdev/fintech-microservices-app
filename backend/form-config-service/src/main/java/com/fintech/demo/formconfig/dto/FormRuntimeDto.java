package com.fintech.demo.formconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormRuntimeDto {
    private String formType;
    private String formName;
    private String description;
    private Boolean isMultiPage;
    private List<PageRuntimeDto> pages;
    private Map<String, Object> model;
    private Map<String, Object> options;
    private List<RouteDto> routes;
    private List<RuleDto> rules;
    private Integer version;
}
