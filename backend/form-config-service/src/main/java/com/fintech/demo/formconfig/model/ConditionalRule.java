package com.fintech.demo.formconfig.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "conditional_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConditionalRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_definition_id", nullable = false)
    private FormDefinition formDefinition;
    
    @Column(name = "rule_name", nullable = false)
    private String ruleName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 50)
    private RuleType ruleType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 50)
    private TargetType targetType;
    
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    
    @Column(name = "condition_field", nullable = false, length = 100)
    private String conditionField;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "condition_operator", nullable = false, length = 50)
    private ConditionOperator conditionOperator;
    
    @Column(name = "condition_value", columnDefinition = "TEXT")
    private String conditionValue;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private RuleAction action;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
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
    
    public enum RuleType {
        FIELD_VISIBILITY,
        PAGE_VISIBILITY,
        ROUTE_CONDITION
    }
    
    public enum TargetType {
        FIELD,
        PAGE,
        ROUTE
    }
    
    public enum ConditionOperator {
        EQUALS,
        NOT_EQUALS,
        GREATER_THAN,
        LESS_THAN,
        GREATER_THAN_OR_EQUALS,
        LESS_THAN_OR_EQUALS,
        CONTAINS,
        NOT_CONTAINS,
        IN,
        NOT_IN,
        IS_EMPTY,
        IS_NOT_EMPTY
    }
    
    public enum RuleAction {
        SHOW,
        HIDE,
        ENABLE,
        DISABLE,
        SKIP,
        REQUIRE,
        OPTIONAL
    }
}
