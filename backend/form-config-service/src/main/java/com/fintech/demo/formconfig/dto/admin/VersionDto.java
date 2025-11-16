package com.fintech.demo.formconfig.dto.admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VersionDto {
    
    private Long id;
    private Integer version;
    private String versionNotes;
    private Map<String, Object> snapshotData;
    private String createdBy;
    private LocalDateTime createdAt;
}
