package com.fintech.demo.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "personal_loan_applications")
public class PersonalLoanApplication extends BaseApplication {
    
    @Column(unique = true)
    private String applicationNumber;
    
    // Personal Information
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    private String ssn;
    
    // Address
    @Column(name = "street_address")
    private String streetAddress;
    
    private String city;
    private String state;
    
    @Column(name = "zip_code")
    private String zipCode;
    
    // Loan Information
    @Column(nullable = false, name = "loan_purpose")
    private String loanPurpose;
    
    @Column(nullable = false, name = "loan_term_months")
    private Integer loanTermMonths;
    
    @Column(name = "interest_rate")
    private BigDecimal interestRate;
    
    @Column(name = "monthly_payment")
    private BigDecimal monthlyPayment;
    
    // Financial Information
    @Column(name = "employment_status")
    private String employmentStatus;
    
    private String employer;
    private String occupation;
    
    @Column(name = "years_employed")
    private Integer yearsEmployed;
    
    @Column(name = "months_employed")
    private Integer monthsEmployed;
    
    @Column(name = "annual_income")
    private BigDecimal annualIncome;
    
    @Column(name = "employment_years")
    private Integer employmentYears;
    
    // Credit Information
    @Column(name = "credit_score")
    private Integer creditScore;
    
    @Column(name = "monthly_housing_payment")
    private BigDecimal monthlyHousingPayment;
    
    @Column(name = "other_monthly_debt_payments")
    private BigDecimal otherMonthlyDebtPayments;
    
    @Column(name = "debt_to_income_ratio")
    private BigDecimal debtToIncomeRatio;
    
    @Column(name = "has_bankruptcy")
    private Boolean hasBankruptcy;
    
    @Column(name = "has_foreclosure")
    private Boolean hasForeclosure;
    
    // Collateral Information
    @Column(name = "has_collateral")
    private Boolean hasCollateral;
    
    @Column(name = "collateral_type")
    private String collateralType;
    
    @Column(name = "collateral_value")
    private BigDecimal collateralValue;
    
    @Column(name = "housing_status")
    private String housingStatus;
    
    @Column(name = "monthly_rent")
    private BigDecimal monthlyRent;
    
    @Column(length = 2000)
    private String additionalInfo;
    
    @Column(length = 2000)
    private String reviewNotes;
}
