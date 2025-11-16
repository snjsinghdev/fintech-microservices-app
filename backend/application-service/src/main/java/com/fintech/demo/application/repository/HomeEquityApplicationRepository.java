package com.fintech.demo.application.repository;

import com.fintech.demo.application.entity.HomeEquityApplication;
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
public interface HomeEquityApplicationRepository extends JpaRepository<HomeEquityApplication, Long> {
    
    Optional<HomeEquityApplication> findByApplicationNumber(String applicationNumber);
    
    Page<HomeEquityApplication> findByUserId(Long userId, Pageable pageable);
    
    Page<HomeEquityApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);
    
    Page<HomeEquityApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    
    /**
     * Find by property type
     */
    Page<HomeEquityApplication> findByPropertyType(String propertyType, Pageable pageable);
    
    /**
     * Find by property address
     */
    List<HomeEquityApplication> findByPropertyAddress(String propertyAddress);
    
    /**
     * Find applications with second mortgage
     */
    @Query("SELECT h FROM HomeEquityApplication h WHERE h.hasSecondMortgage = true")
    List<HomeEquityApplication> findApplicationsWithSecondMortgage();
    
    /**
     * Find by LTV ratio range
     */
    @Query("SELECT h FROM HomeEquityApplication h WHERE h.loanToValueRatio BETWEEN :minLtv AND :maxLtv")
    List<HomeEquityApplication> findByLtvRange(@Param("minLtv") BigDecimal minLtv,
                                               @Param("maxLtv") BigDecimal maxLtv);
    
    /**
     * Find by property value range
     */
    @Query("SELECT h FROM HomeEquityApplication h WHERE h.propertyValue BETWEEN :minValue AND :maxValue")
    List<HomeEquityApplication> findByPropertyValueRange(@Param("minValue") BigDecimal minValue,
                                                         @Param("maxValue") BigDecimal maxValue);
    
    /**
     * Find by requested amount range
     */
    @Query("SELECT h FROM HomeEquityApplication h WHERE h.requestedAmount BETWEEN :minAmount AND :maxAmount")
    List<HomeEquityApplication> findByRequestedAmountRange(@Param("minAmount") BigDecimal minAmount,
                                                           @Param("maxAmount") BigDecimal maxAmount);
    
    /**
     * Find by first mortgage lender
     */
    List<HomeEquityApplication> findByFirstMortgageLender(String lender);
    
    Long countByStatus(ApplicationStatus status);
    
    Long countByUserId(Long userId);
    
    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    @Query("SELECT h FROM HomeEquityApplication h WHERE h.status IN ('PENDING', 'ADDITIONAL_INFO_REQUIRED') ORDER BY h.createdAt ASC")
    List<HomeEquityApplication> findApplicationsRequiringReview();
    
    /**
     * Get average LTV by property type
     */
    @Query("SELECT h.propertyType, AVG(h.loanToValueRatio) FROM HomeEquityApplication h WHERE h.status = com.fintech.demo.application.entity.ApplicationStatus.APPROVED GROUP BY h.propertyType")
    List<Object[]> getAverageLtvByPropertyType();
}
