package com.fintech.demo.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "credit_card_applications")
public class CreditCardApplication extends BaseApplication {
    
    @Column(unique = true)
    private String applicationNumber;
    
    // Personal Information
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    private String applicantName;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    private String ssn;
    
    // Address Information
    @Column(name = "street_address")
    private String streetAddress;
    
    private String city;
    private String state;
    
    @Column(name = "zip_code")
    private String zipCode;
    
    // Employment Information
    @Column(name = "employment_status")
    private String employmentStatus;
    
    @Column(name = "employer_name")
    private String employerName;
    
    @Column(name = "job_title")
    private String jobTitle;
    
    @Column(name = "years_at_job")
    private Integer yearsAtJob;
    
    @Column(name = "annual_income")
    private BigDecimal annualIncome;
    
    // Financial Information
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
    
    // Credit Card Specific Information
    @Column(nullable = false, name = "card_type")
    private String cardType; // PLATINUM, GOLD, SILVER, BASIC
    
    @Column(nullable = false, name = "requested_credit_limit")
    private BigDecimal requestedCreditLimit;
    
    @Column(name = "approved_credit_limit")
    private BigDecimal approvedCreditLimit;
    
    @Column(name = "has_balance_transfer")
    private Boolean hasBalanceTransfer;
    
    @Column(name = "balance_transfer_amount")
    private BigDecimal balanceTransferAmount;
    
    @Column(name = "has_authorized_users")
    private Boolean hasAuthorizedUsers;
    
    @Column(name = "number_of_authorized_users")
    private Integer numberOfAuthorizedUsers;
    
    @Column(name = "housing_status")
    private String housingStatus; // OWN, RENT, MORTGAGE
    
    @Column(name = "monthly_rent")
    private BigDecimal monthlyRent;
    
    @Column(name = "has_other_credit_cards")
    private Boolean hasOtherCreditCards;
    
    @Column(name = "number_of_credit_cards")
    private Integer numberOfCreditCards;
    
    @Column(length = 2000)
    private String additionalInfo;
    
    @Column(length = 2000)
    private String reviewNotes;
}
