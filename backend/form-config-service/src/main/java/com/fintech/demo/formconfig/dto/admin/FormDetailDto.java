package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.dto.PageRuntimeDto;
import com.fintech.demo.formconfig.dto.RouteDto;
import com.fintech.demo.formconfig.model.FormDefinition;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormDetailDto {
    
    private Long id;
    private String formType;
    private String formName;
    private String description;
    private FormDefinition.FormStatus status;
    private Integer version;
    private Boolean isMultiPage;
    private Boolean allowSaveProgress;
    private Boolean requiresAuthentication;
    private Map<String, Object> metadata;
    private List<PageRuntimeDto> pages;
    private List<RouteDto> routes;
    private String createdBy;
    private LocalDateTime createdAt;
    private String lastModifiedBy;
    private LocalDateTime lastModifiedAt;
}
