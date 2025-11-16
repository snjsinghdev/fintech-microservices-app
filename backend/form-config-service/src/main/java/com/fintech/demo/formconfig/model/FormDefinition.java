package com.fintech.demo.formconfig.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "form_definitions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormDefinition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "form_type", nullable = false, unique = true, length = 100)
    private String formType;
    
    @Column(name = "form_name", nullable = false)
    private String formName;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "application_type", length = 100)
    private String applicationType;
    
    @Column(name = "product_code", length = 100)
    private String productCode;
    
    @Column(name = "is_multi_page")
    private Boolean isMultiPage = true;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private FormStatus status = FormStatus.DRAFT;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "version")
    private Integer version = 1;
    
    @Column(name = "parent_version_id")
    private Long parentVersionId;
    
    @OneToMany(mappedBy = "formDefinition", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceOrder ASC")
    private List<FormPage> pages = new ArrayList<>();
    
    @OneToMany(mappedBy = "formDefinition", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FormRoute> routes = new ArrayList<>();
    
    @OneToMany(mappedBy = "formDefinition", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ConditionalRule> rules = new ArrayList<>();
    
    @OneToMany(mappedBy = "formDefinition", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FormVersion> versions = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum FormStatus {
        DRAFT,
        PUBLISHED,
        ARCHIVED
    }
}
