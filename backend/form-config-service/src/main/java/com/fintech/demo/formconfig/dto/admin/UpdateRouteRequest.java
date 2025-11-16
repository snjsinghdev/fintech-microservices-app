package com.fintech.demo.formconfig.dto.admin;

import com.fintech.demo.formconfig.model.FormRoute;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRouteRequest {
    
    private Long toPageId;
    
    private FormRoute.RouteType routeType;
    
    private String condition;
    
    private Integer priority;
    
    private Boolean isActive;
}
