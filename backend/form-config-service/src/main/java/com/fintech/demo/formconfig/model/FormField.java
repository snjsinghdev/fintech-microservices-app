package com.fintech.demo.formconfig.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "form_fields", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"page_id", "field_key"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormField {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private FormPage page;
    
    @Column(name = "field_key", nullable = false, length = 100)
    private String fieldKey;
    
    @Column(name = "field_type", nullable = false, length = 50)
    private String fieldType;
    
    @Column(name = "label", nullable = false)
    private String label;
    
    @Column(name = "placeholder")
    private String placeholder;
    
    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;
    
    @Column(name = "help_text", columnDefinition = "TEXT")
    private String helpText;
    
    @Column(name = "sequence_order", nullable = false)
    private Integer sequenceOrder;
    
    @Column(name = "required")
    private Boolean required = false;
    
    @Column(name = "readonly")
    private Boolean readonly = false;
    
    @Column(name = "field_group", length = 100)
    private String fieldGroup;
    
    @Column(name = "column_width")
    private Integer columnWidth = 12;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "validation_rules", columnDefinition = "jsonb")
    private Map<String, Object> validationRules;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_options", columnDefinition = "jsonb")
    private Map<String, Object> fieldOptions;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "props", columnDefinition = "jsonb")
    private Map<String, Object> props;
    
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
}
