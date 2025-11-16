package com.fintech.demo.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "home_equity_applications")
public class HomeEquityApplication extends BaseApplication {
    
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
    
    @Column(name = "credit_score")
    private Integer creditScore;
    
    @Column(name = "monthly_housing_payment")
    private BigDecimal monthlyHousingPayment;
    
    @Column(name = "other_monthly_debt_payments")
    private BigDecimal otherMonthlyDebtPayments;
    
    @Column(name = "has_bankruptcy")
    private Boolean hasBankruptcy;
    
    @Column(name = "has_foreclosure")
    private Boolean hasForeclosure;
    
    // Loan Information
    @Column(name = "loan_purpose")
    private String loanPurpose;
    
    @Column(nullable = false, name = "loan_term_months")
    private Integer loanTermMonths;
    
    @Column(name = "interest_rate")
    private BigDecimal interestRate;
    
    @Column(name = "monthly_payment")
    private BigDecimal monthlyPayment;
    
    // Property Information
    @Column(nullable = false, name = "property_address")
    private String propertyAddress;
    
    @Column(name = "property_city")
    private String propertyCity;
    
    @Column(name = "property_state")
    private String propertyState;
    
    @Column(name = "property_zip_code")
    private String propertyZipCode;
    
    @Column(name = "property_type")
    private String propertyType;
    
    @Column(nullable = false, name = "property_value")
    private BigDecimal propertyValue;
    
    @Column(name = "year_purchased")
    private Integer yearPurchased;
    
    @Column(name = "purchase_price")
    private BigDecimal purchasePrice;
    
    // Mortgage Information
    @Column(nullable = false, name = "current_mortgage_balance")
    private BigDecimal currentMortgageBalance;
    
    @Column(name = "first_mortgage_balance")
    private BigDecimal firstMortgageBalance;
    
    @Column(name = "first_mortgage_payment")
    private BigDecimal firstMortgagePayment;
    
    @Column(name = "first_mortgage_lender")
    private String firstMortgageLender;
    
    @Column(name = "has_second_mortgage")
    private Boolean hasSecondMortgage;
    
    @Column(name = "second_mortgage_balance")
    private BigDecimal secondMortgageBalance;
    
    @Column(name = "second_mortgage_payment")
    private BigDecimal secondMortgagePayment;
    
    @Column(name = "loan_to_value_ratio")
    private BigDecimal loanToValueRatio;
    
    @Column(name = "purpose_of_loan")
    private String purposeOfLoan;
    
    @Column(length = 2000)
    private String additionalInfo;
    
    @Column(length = 2000)
    private String reviewNotes;
}
