package com.fintech.demo.formconfig.repository;

import com.fintech.demo.formconfig.model.FormAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FormAuditLogRepository extends JpaRepository<FormAuditLog, Long> {
    
    List<FormAuditLog> findByFormDefinitionIdOrderByPerformedAtDesc(Long formDefinitionId);
    
    Page<FormAuditLog> findByFormDefinitionId(Long formDefinitionId, Pageable pageable);
    
    List<FormAuditLog> findByPerformedBy(String username);
    
    List<FormAuditLog> findByAction(String action);
    
    List<FormAuditLog> findByPerformedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}
