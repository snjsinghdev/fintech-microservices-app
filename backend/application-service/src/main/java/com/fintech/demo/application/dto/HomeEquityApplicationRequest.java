package com.fintech.demo.application.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class HomeEquityApplicationRequest {
    
    // Personal Information
    @NotBlank @Size(min = 2, max = 50)
    private String firstName;
    
    @NotBlank @Size(min = 2, max = 50)
    private String lastName;
    
    @Size(max = 50)
    private String middleName;
    
    // Convenience getter for full name
    public String getApplicantName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }
    
    @NotNull @Past
    private LocalDate dateOfBirth;
    
    @NotBlank
    @Pattern(regexp = "^\\d{3}-\\d{2}-\\d{4}$")
    private String ssn;
    
    @NotBlank @Email
    private String email;
    
    @NotBlank
    @Pattern(regexp = "^\\d{3}-\\d{3}-\\d{4}$")
    private String phoneNumber;
    
    // Address
    @NotBlank
    private String streetAddress;
    
    @NotBlank
    private String city;
    
    @NotBlank
    private String state;
    
    @NotBlank
    @Pattern(regexp = "^\\d{5}$")
    private String zipCode;
    
    @NotBlank
    private String country;
    
    @NotBlank
    private String residenceType;
    
    @NotNull @Min(0)
    private Integer yearsAtAddress;
    
    @NotNull @Min(0) @Max(11)
    private Integer monthsAtAddress;
    
    // Financial Information
    @NotBlank
    private String employmentStatus;
    
    private String employer;
    
    // Convenience getters
    public String getEmployerName() {
        return employer;
    }
    
    private String occupation;
    
    public String getJobTitle() {
        return occupation;
    }
    
    private Integer yearsEmployed;
    
    public Integer getYearsAtJob() {
        return yearsEmployed;
    }
    
    private Integer monthsEmployed;
    
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal annualIncome;
    
    // Credit Information
    @Min(300) @Max(850)
    private Integer creditScore;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal monthlyHousingPayment;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal otherMonthlyDebtPayments;
    
    private Boolean hasBankruptcy = false;
    private Boolean hasForeclosure = false;
    
    // Loan Details
    @NotBlank(message = "Loan purpose is required")
    private String loanPurpose;
    
    @NotNull(message = "Requested amount is required")
    @DecimalMin(value = "10000.00", message = "Minimum amount is $10,000")
    @DecimalMax(value = "500000.00", message = "Maximum amount is $500,000")
    private BigDecimal requestedAmount;
    
    @NotNull
    @Min(12) @Max(360)
    private Integer termMonths;
    
    // Convenience getter
    public Integer getLoanTerm() {
        return termMonths;
    }
    
    // Property Information
    @NotBlank(message = "Property address is required")
    private String propertyAddress;
    
    @NotBlank
    private String propertyCity;
    
    @NotBlank
    private String propertyState;
    
    @NotBlank
    @Pattern(regexp = "^\\d{5}$")
    private String propertyZipCode;
    
    @NotBlank(message = "Property type is required")
    private String propertyType;
    
    @NotNull(message = "Property value is required")
    @DecimalMin(value = "50000.00")
    private BigDecimal propertyValue;
    
    @NotNull
    @Min(1900) @Max(2025)
    private Integer yearPurchased;
    
    @NotNull
    @DecimalMin("1.00")
    private BigDecimal purchasePrice;
    
    // Mortgage Information
    @NotNull(message = "First mortgage balance is required")
    @DecimalMin("0.00")
    private BigDecimal firstMortgageBalance;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal firstMortgagePayment;
    
    @NotBlank(message = "First mortgage lender is required")
    private String firstMortgageLender;
    
    private Boolean hasSecondMortgage = false;
    private BigDecimal secondMortgageBalance;
    private BigDecimal secondMortgagePayment;
}
