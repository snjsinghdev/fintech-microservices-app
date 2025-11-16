package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormFieldRepository extends JpaRepository<FormField, Long> {
    
    List<FormField> findByPageIdOrderBySequenceOrderAsc(Long pageId);
    
    Optional<FormField> findByPageIdAndFieldKey(Long pageId, String fieldKey);
    
    @Query("SELECT MAX(f.sequenceOrder) FROM FormField f WHERE f.page.id = :pageId")
    Optional<Integer> findMaxSequenceOrder(Long pageId);
    
    List<FormField> findByFieldGroup(String fieldGroup);
    
    boolean existsByPageIdAndFieldKey(Long pageId, String fieldKey);
}
