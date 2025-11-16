package com.fintech.demo.application.repository;

import com.fintech.demo.application.entity.PersonalLoanApplication;
import com.fintech.demo.application.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PersonalLoanApplicationRepository extends JpaRepository<PersonalLoanApplication, Long> {
    
    Optional<PersonalLoanApplication> findByApplicationNumber(String applicationNumber);
    
    Page<PersonalLoanApplication> findByUserId(Long userId, Pageable pageable);
    
    Page<PersonalLoanApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);
    
    Page<PersonalLoanApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    
    /**
     * Find by loan purpose
     */
    Page<PersonalLoanApplication> findByLoanPurpose(String loanPurpose, Pageable pageable);
    
    /**
     * Find applications with collateral
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.hasCollateral = true")
    List<PersonalLoanApplication> findApplicationsWithCollateral();
    
    /**
     * Find by debt-to-income ratio range
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.debtToIncomeRatio BETWEEN :minRatio AND :maxRatio")
    List<PersonalLoanApplication> findByDebtToIncomeRatioRange(@Param("minRatio") BigDecimal minRatio,
                                                                @Param("maxRatio") BigDecimal maxRatio);
    
    /**
     * Find applications with bankruptcy history
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.hasBankruptcy = true")
    List<PersonalLoanApplication> findApplicationsWithBankruptcy();
    
    /**
     * Find applications with foreclosure history
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.hasForeclosure = true")
    List<PersonalLoanApplication> findApplicationsWithForeclosure();
    
    /**
     * Find by loan amount range
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.requestedAmount BETWEEN :minAmount AND :maxAmount")
    List<PersonalLoanApplication> findByLoanAmountRange(@Param("minAmount") BigDecimal minAmount,
                                                        @Param("maxAmount") BigDecimal maxAmount);
    
    Long countByStatus(ApplicationStatus status);
    
    Long countByUserId(Long userId);
    
    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    @Query("SELECT p FROM PersonalLoanApplication p WHERE p.status IN ('PENDING', 'ADDITIONAL_INFO_REQUIRED') ORDER BY p.createdAt ASC")
    List<PersonalLoanApplication> findApplicationsRequiringReview();
    
    /**
     * Get statistics by loan purpose
     */
    @Query("SELECT p.loanPurpose, COUNT(p), AVG(p.requestedAmount) FROM PersonalLoanApplication p GROUP BY p.loanPurpose")
    List<Object[]> getStatisticsByLoanPurpose();
    
    /**
     * Find high-risk applications (high DTI or credit issues)
     */
    @Query("SELECT p FROM PersonalLoanApplication p WHERE " +
           "p.debtToIncomeRatio > :maxDti OR p.hasBankruptcy = true OR p.hasForeclosure = true")
    List<PersonalLoanApplication> findHighRiskApplications(@Param("maxDti") BigDecimal maxDti);
}
