package com.fintech.demo.formconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageRuntimeDto {
    private Long id;
    private String pageKey;
    private String pageTitle;
    private String pageSubtitle;
    private Integer sequenceOrder;
    private Boolean isOptional;
    private String icon;
    private List<FieldDto> fields;
}
