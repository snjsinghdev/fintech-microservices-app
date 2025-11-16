package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormPageRepository extends JpaRepository<FormPage, Long> {
    
    List<FormPage> findByFormDefinitionIdOrderBySequenceOrderAsc(Long formDefinitionId);
    
    Optional<FormPage> findByFormDefinitionIdAndPageKey(Long formDefinitionId, String pageKey);
    
    @Query("SELECT MAX(p.sequenceOrder) FROM FormPage p WHERE p.formDefinition.id = :formDefinitionId")
    Optional<Integer> findMaxSequenceOrder(Long formDefinitionId);
    
    boolean existsByFormDefinitionIdAndPageKey(Long formDefinitionId, String pageKey);
}
