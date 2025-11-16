package com.fintech.demo.formconfig.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteDto {
    private Long id;
    private String fromPageKey;
    private String toPageKey;
    private String routeType;
    private Integer priority;
    private Boolean isDefault;
}
