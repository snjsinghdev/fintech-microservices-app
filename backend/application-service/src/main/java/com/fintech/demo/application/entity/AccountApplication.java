package com.fintech.demo.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "account_applications")
public class AccountApplication extends BaseApplication {
    
    @Column(unique = true)
    private String applicationNumber;
    
    // Personal Information
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "middle_name")
    private String middleName;
    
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
    
    private String country;
    
    @Column(name = "residence_type")
    private String residenceType;
    
    @Column(name = "years_at_address")
    private Integer yearsAtAddress;
    
    @Column(name = "months_at_address")
    private Integer monthsAtAddress;
    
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
    
    // Account Information
    @Column(nullable = false, name = "account_type")
    private String accountType; // CHECKING, SAVINGS, MONEY_MARKET
    
    @Column(name = "initial_deposit")
    private BigDecimal initialDeposit;
    
    @Column(name = "purpose_of_account")
    private String purposeOfAccount;
    
    @Column(name = "overdraft_protection")
    private Boolean overdraftProtection;
    
    @Column(name = "debit_card")
    private Boolean debitCard;
    
    @Column(name = "online_banking")
    private Boolean onlineBanking;
    
    // Joint Account Information
    @Column(name = "is_joint_account")
    private Boolean isJointAccount;
    
    @Column(name = "joint_applicant_first_name")
    private String jointApplicantFirstName;
    
    @Column(name = "joint_applicant_last_name")
    private String jointApplicantLastName;
    
    @Column(name = "joint_applicant_ssn")
    private String jointApplicantSSN;
    
    @Column(name = "joint_applicant_date_of_birth")
    private LocalDate jointApplicantDateOfBirth;
    
    // Additional fields
    @Column(length = 500, name = "additional_services")
    private String additionalServices;
    
    @Column(name = "preferred_branch")
    private String preferredBranch;
    
    @Column(name = "referral_code")
    private String referralCode;
    
    @Column(length = 2000)
    private String additionalInfo;
    
    @Column(length = 2000)
    private String reviewNotes;
}
