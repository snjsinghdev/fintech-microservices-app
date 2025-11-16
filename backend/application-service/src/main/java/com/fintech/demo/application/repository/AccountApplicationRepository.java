package com.fintech.demo.application.repository;

import com.fintech.demo.application.entity.AccountApplication;
import com.fintech.demo.application.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountApplicationRepository extends JpaRepository<AccountApplication, Long> {
    
    /**
     * Find application by application number
     */
    Optional<AccountApplication> findByApplicationNumber(String applicationNumber);
    
    /**
     * Find all applications for a specific user
     */
    Page<AccountApplication> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find applications by user ID and status
     */
    Page<AccountApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);
    
    /**
     * Find applications by status
     */
    Page<AccountApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    
    /**
     * Find applications by account type
     */
    Page<AccountApplication> findByAccountType(String accountType, Pageable pageable);
    
    /**
     * Find applications within date range
     */
    @Query("SELECT a FROM AccountApplication a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    List<AccountApplication> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);
    
    /**
     * Count applications by status
     */
    Long countByStatus(ApplicationStatus status);
    
    /**
     * Count applications for a user
     */
    Long countByUserId(Long userId);
    
    /**
     * Find pending applications older than specified date
     */
    @Query("SELECT a FROM AccountApplication a WHERE a.status = :status AND a.createdAt < :date")
    List<AccountApplication> findStaleApplications(@Param("status") ApplicationStatus status, 
                                                   @Param("date") LocalDateTime date);
    
    /**
     * Check if user has existing pending application
     */
    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    /**
     * Find applications by email (for duplicate checking)
     */
    List<AccountApplication> findByEmail(String email);
    
    /**
     * Find applications requiring review (pending or additional info needed)
     */
    @Query("SELECT a FROM AccountApplication a WHERE a.status IN ('PENDING', 'ADDITIONAL_INFO_REQUIRED') ORDER BY a.createdAt ASC")
    List<AccountApplication> findApplicationsRequiringReview();
    
    /**
     * Get application statistics for dashboard
     */
    @Query("SELECT a.status, COUNT(a) FROM AccountApplication a GROUP BY a.status")
    List<Object[]> getApplicationStatistics();
}
