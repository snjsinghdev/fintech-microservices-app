package com.fintech.demo.application.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PersonalLoanApplicationRequest {
    
    // Personal Information
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50)
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50)
    private String lastName;
    
    @Size(max = 50)
    private String middleName;
    
    // Convenience getter for full name
    public String getApplicantName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }
    
    @NotNull(message = "Date of birth is required")
    @Past
    private LocalDate dateOfBirth;
    
    @NotBlank(message = "SSN is required")
    @Pattern(regexp = "^\\d{3}-\\d{2}-\\d{4}$", message = "SSN must be in format XXX-XX-XXXX")
    private String ssn;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\d{3}-\\d{3}-\\d{4}$", message = "Phone must be in format XXX-XXX-XXXX")
    private String phoneNumber;
    
    // Address
    @NotBlank(message = "Street address is required")
    private String streetAddress;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "State is required")
    private String state;
    
    @NotBlank(message = "ZIP code is required")
    @Pattern(regexp = "^\\d{5}$", message = "ZIP code must be 5 digits")
    private String zipCode;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    @NotBlank(message = "Residence type is required")
    private String residenceType;
    
    @NotNull @Min(0)
    private Integer yearsAtAddress;
    
    @NotNull @Min(0) @Max(11)
    private Integer monthsAtAddress;
    
    // Financial Information
    @NotBlank(message = "Employment status is required")
    private String employmentStatus;
    
    private String employer;
    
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
    
    @NotNull(message = "Annual income is required")
    @DecimalMin(value = "0.01", message = "Annual income must be greater than zero")
    private BigDecimal annualIncome;
    
    // Loan Details
    @NotBlank(message = "Loan purpose is required")
    private String loanPurpose;
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum loan amount is $1,000")
    @DecimalMax(value = "100000.00", message = "Maximum loan amount is $100,000")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Term is required")
    @Min(value = 12, message = "Minimum term is 12 months")
    @Max(value = 84, message = "Maximum term is 84 months")
    private Integer termMonths;
    
    public Integer getLoanTerm() {
        return termMonths;
    }
    
    // Collateral
    private Boolean hasCollateral = false;
    private String collateralType;
    private BigDecimal collateralValue;
    private String collateralDescription;
    
    // Housing Information
    private String housingStatus;
    private BigDecimal monthlyRent;
    
    public String getHousingStatus() {
        return housingStatus;
    }
    
    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }
    
    // Debt Information
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal monthlyHousingPayment;
    
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal otherMonthlyDebtPayments;
    
    // Credit History
    private Boolean hasBankruptcy = false;
    private Integer bankruptcyYear;
    
    private Boolean hasForeclosure = false;
    private Integer foreclosureYear;
}
