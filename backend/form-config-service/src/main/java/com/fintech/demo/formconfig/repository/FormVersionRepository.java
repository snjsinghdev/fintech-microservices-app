package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormVersionRepository extends JpaRepository<FormVersion, Long> {
    
    List<FormVersion> findByFormDefinitionIdOrderByVersionNumberDesc(Long formDefinitionId);
    
    Optional<FormVersion> findByFormDefinitionIdAndVersionNumber(Long formDefinitionId, Integer versionNumber);
    
    @Query("SELECT v FROM FormVersion v WHERE v.formDefinition.id = :formDefId AND v.isActive = true")
    Optional<FormVersion> findActiveVersion(Long formDefId);
    
    @Query("SELECT MAX(v.versionNumber) FROM FormVersion v WHERE v.formDefinition.id = :formDefId")
    Optional<Integer> findLatestVersionNumber(Long formDefId);
}
