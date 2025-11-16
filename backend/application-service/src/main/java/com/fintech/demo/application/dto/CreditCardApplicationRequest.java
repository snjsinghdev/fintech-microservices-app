package com.fintech.demo.application.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class CreditCardApplicationRequest {
    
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
    
    // Convenience getter for employer name
    public String getEmployerName() {
        return employer;
    }
    
    private String occupation;
    
    // Convenience getter for job title
    public String getJobTitle() {
        return occupation;
    }
    
    private Integer yearsEmployed;
    
    // Convenience getter for years at job
    public Integer getYearsAtJob() {
        return yearsEmployed;
    }
    
    private Integer monthsEmployed;
    
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal annualIncome;
    
    // Card Details
    @NotBlank(message = "Card type is required")
    private String cardType;
    
    @NotNull(message = "Requested credit limit is required")
    @DecimalMin(value = "500.00", message = "Minimum credit limit is $500")
    @DecimalMax(value = "50000.00", message = "Maximum credit limit is $50,000")
    private BigDecimal requestedCreditLimit;
    
    // Balance Transfer
    private Boolean hasBalanceTransfer = false;
    private BigDecimal balanceTransferAmount;
    private String currentCardIssuer;
    
    // Debt Information
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal monthlyHousingPayment;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal otherCreditCardDebt;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal totalMonthlyDebtPayments;
    
    // Convenience getter for other monthly debt payments
    public BigDecimal getOtherMonthlyDebtPayments() {
        return totalMonthlyDebtPayments;
    }
    
    // Credit history flags
    private Boolean hasBankruptcy = false;
    private Boolean hasForeclosure = false;
    
    // Credit Score (if known)
    @Min(300) @Max(850)
    private Integer creditScore;
    
    // Authorized Users
    private Boolean hasAuthorizedUsers = false;
    private Integer numberOfAuthorizedUsers;
    
    // Preferences
    private String preferredRewardProgram;
    private List<String> additionalCardholders;
}
