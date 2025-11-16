package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormDefinitionRepository extends JpaRepository<FormDefinition, Long> {
    
    Optional<FormDefinition> findByFormType(String formType);
    
    List<FormDefinition> findByStatus(FormDefinition.FormStatus status);
    
    List<FormDefinition> findByApplicationType(String applicationType);
    
    List<FormDefinition> findByProductCode(String productCode);
    
    @Query("SELECT f FROM FormDefinition f WHERE f.status = 'PUBLISHED' ORDER BY f.createdAt DESC")
    List<FormDefinition> findAllPublished();
    
    boolean existsByFormType(String formType);
}
