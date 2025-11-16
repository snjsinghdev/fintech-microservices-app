package com.fintech.demo.application.repository;

import com.fintech.demo.application.entity.VehicleLoanApplication;
import com.fintech.demo.application.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleLoanApplicationRepository extends JpaRepository<VehicleLoanApplication, Long> {
    
    Optional<VehicleLoanApplication> findByApplicationNumber(String applicationNumber);
    
    Page<VehicleLoanApplication> findByUserId(Long userId, Pageable pageable);
    
    Page<VehicleLoanApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status, Pageable pageable);
    
    Page<VehicleLoanApplication> findByStatus(ApplicationStatus status, Pageable pageable);
    
    /**
     * Find by vehicle type
     */
    Page<VehicleLoanApplication> findByVehicleType(String vehicleType, Pageable pageable);
    
    /**
     * Find by vehicle condition
     */
    Page<VehicleLoanApplication> findByVehicleCondition(String vehicleCondition, Pageable pageable);
    
    /**
     * Find by VIN number
     */
    Optional<VehicleLoanApplication> findByVehicleVIN(String vin);
    
    /**
     * Find applications with loan amount in range
     */
    @Query("SELECT v FROM VehicleLoanApplication v WHERE v.requestedAmount BETWEEN :minAmount AND :maxAmount")
    List<VehicleLoanApplication> findByLoanAmountRange(@Param("minAmount") BigDecimal minAmount,
                                                       @Param("maxAmount") BigDecimal maxAmount);
    
    /**
     * Find applications by term length
     */
    List<VehicleLoanApplication> findByTermMonths(Integer termMonths);
    
    /**
     * Find applications with co-applicant
     */
    @Query("SELECT v FROM VehicleLoanApplication v WHERE v.hasCoApplicant = true")
    List<VehicleLoanApplication> findApplicationsWithCoApplicant();
    
    /**
     * Find applications with trade-in
     */
    @Query("SELECT v FROM VehicleLoanApplication v WHERE v.hasTradeIn = true")
    List<VehicleLoanApplication> findApplicationsWithTradeIn();
    
    Long countByStatus(ApplicationStatus status);
    
    Long countByUserId(Long userId);
    
    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);
    
    @Query("SELECT v FROM VehicleLoanApplication v WHERE v.status IN ('PENDING', 'ADDITIONAL_INFO_REQUIRED') ORDER BY v.createdAt ASC")
    List<VehicleLoanApplication> findApplicationsRequiringReview();
    
    /**
     * Get average loan amount by vehicle type
     */
    @Query("SELECT v.vehicleType, AVG(v.requestedAmount) FROM VehicleLoanApplication v WHERE v.status = com.fintech.demo.application.entity.ApplicationStatus.APPROVED GROUP BY v.vehicleType")
    List<Object[]> getAverageLoanAmountByVehicleType();
    
    /**
     * Get approval rate statistics
     */
    @Query("SELECT v.vehicleCondition, " +
           "SUM(CASE WHEN v.status = com.fintech.demo.application.entity.ApplicationStatus.APPROVED THEN 1 ELSE 0 END) * 100.0 / COUNT(*) as approvalRate " +
           "FROM VehicleLoanApplication v GROUP BY v.vehicleCondition")
    List<Object[]> getApprovalRateByCondition();
}
