package com.fintech.demo.formconfig.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "form_routes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormRoute {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_definition_id", nullable = false)
    private FormDefinition formDefinition;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_page_id")
    private FormPage fromPage;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_page_id", nullable = false)
    private FormPage toPage;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "route_type", length = 50)
    private RouteType routeType = RouteType.NEXT;
    
    @Column(name = "priority")
    private Integer priority = 0;
    
    @Column(name = "is_default")
    private Boolean isDefault = false;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum RouteType {
        NEXT,
        PREVIOUS,
        CONDITIONAL,
        SKIP
    }
}
