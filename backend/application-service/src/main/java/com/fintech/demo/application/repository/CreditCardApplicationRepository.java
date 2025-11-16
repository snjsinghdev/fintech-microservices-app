package com.fintech.demo.application.repository;

import com.fintech.demo.application.entity.CreditCardApplication;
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
public interface CreditCardApplicationRepository extends JpaRepository<CreditCardApplication, Long> {
    
    Optional<CreditCardApplication> findByApplicationNumber(String applicationNumber);
    
    Page<CreditCardApplication> findByUserId(Long userId, Pageable pageable);
    
    Page<CreditCardApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);
    
    Page<CreditCardApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    
    /**
     * Find by card type
     */
    Page<CreditCardApplication> findByCardType(String cardType, Pageable pageable);
    
    /**
     * Find applications with balance transfer
     */
    @Query("SELECT c FROM CreditCardApplication c WHERE c.hasBalanceTransfer = true")
    List<CreditCardApplication> findApplicationsWithBalanceTransfer();
    
    /**
     * Find by credit score range
     */
    @Query("SELECT c FROM CreditCardApplication c WHERE c.creditScore BETWEEN :minScore AND :maxScore")
    List<CreditCardApplication> findByCreditScoreRange(@Param("minScore") Integer minScore,
                                                       @Param("maxScore") Integer maxScore);
    
    /**
     * Find by requested credit limit range
     */
    @Query("SELECT c FROM CreditCardApplication c WHERE c.requestedCreditLimit BETWEEN :minLimit AND :maxLimit")
    List<CreditCardApplication> findByRequestedLimitRange(@Param("minLimit") BigDecimal minLimit,
                                                          @Param("maxLimit") BigDecimal maxLimit);
    
    Long countByStatus(ApplicationStatus status);
    
    Long countByUserId(Long userId);
    
    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    @Query("SELECT c FROM CreditCardApplication c WHERE c.status IN ('PENDING', 'ADDITIONAL_INFO_REQUIRED') ORDER BY c.createdAt ASC")
    List<CreditCardApplication> findApplicationsRequiringReview();
    
    /**
     * Get statistics by card type
     */
    @Query("SELECT c.cardType, COUNT(c), AVG(c.requestedCreditLimit) FROM CreditCardApplication c GROUP BY c.cardType")
    List<Object[]> getStatisticsByCardType();
    
    /**
     * Get approval rate by credit score ranges
     */
    @Query("SELECT " +
           "CASE WHEN c.creditScore < 650 THEN 'Poor' " +
           "     WHEN c.creditScore < 700 THEN 'Fair' " +
           "     WHEN c.creditScore < 750 THEN 'Good' " +
           "     ELSE 'Excellent' END as scoreRange, " +
           "SUM(CASE WHEN c.status = 'APPROVED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) as approvalRate " +
           "FROM CreditCardApplication c GROUP BY scoreRange")
    List<Object[]> getApprovalRateByCreditScore();
    
    /**
     * Find instant decision eligible applications (good credit, reasonable limit)
     */
    @Query("SELECT c FROM CreditCardApplication c WHERE " +
           "c.creditScore >= :minScore AND c.requestedCreditLimit <= :maxLimit AND c.status = 'PENDING'")
    List<CreditCardApplication> findInstantDecisionEligible(@Param("minScore") Integer minScore,
                                                            @Param("maxLimit") BigDecimal maxLimit);
}
