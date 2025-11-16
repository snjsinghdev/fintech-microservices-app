package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.model.FormDefinition;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormSummaryDto {
    
    private Long id;
    private String formType;
    private String formName;
    private String description;
    private FormDefinition.FormStatus status;
    private Integer version;
    private Integer pageCount;
    private Integer fieldCount;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;
}
