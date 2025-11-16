package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.model.FormRoute;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRouteRequest {
    
    @NotNull(message = "From page ID is required")
    private Long fromPageId;
    
    private Long toPageId;
    
    @NotNull(message = "Route type is required")
    private FormRoute.RouteType routeType;
    
    private String condition;
    
    private Integer priority = 0;
    
    private Boolean isActive = true;
}
