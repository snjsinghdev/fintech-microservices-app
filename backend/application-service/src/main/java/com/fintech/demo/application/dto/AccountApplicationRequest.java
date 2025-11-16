package com.fintech.demo.application.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AccountApplicationRequest {
    
    // Personal Information
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    private String middleName;
    
    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;
    
    @NotBlank(message = "SSN is required")
    private String ssn;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    // Address
    @NotBlank(message = "Street address is required")
    private String streetAddress;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "State is required")
    private String state;
    
    @NotBlank(message = "Zip code is required")
    private String zipCode;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    @NotBlank(message = "Residence type is required")
    private String residenceType;
    
    private Integer yearsAtAddress;
    private Integer monthsAtAddress;
    
    // Financial Information
    @NotBlank(message = "Employment status is required")
    private String employmentStatus;
    
    private String employer;
    private String occupation;
    private Integer yearsEmployed;
    private Integer monthsEmployed;
    
    @NotNull(message = "Annual income is required")
    @DecimalMin(value = "0.00", message = "Annual income must be positive")
    private BigDecimal annualIncome;
    
    // Account Information
    @NotBlank(message = "Account type is required")
    private String accountType;
    
    @DecimalMin(value = "0.00", message = "Initial deposit must be positive")
    private BigDecimal initialDeposit;
    
    private String purposeOfAccount;
    
    private Boolean overdraftProtection;
    private Boolean debitCard;
    private Boolean onlineBanking;
    
    // Joint Account Information
    private Boolean isJointAccount;
    private String jointApplicantFirstName;
    private String jointApplicantLastName;
    private String jointApplicantSSN;
    private LocalDate jointApplicantDateOfBirth;
    
    // Additional fields
    private String[] additionalServices;
    private String preferredBranch;
    private String referralCode;
    
    private String additionalInfo;
}
