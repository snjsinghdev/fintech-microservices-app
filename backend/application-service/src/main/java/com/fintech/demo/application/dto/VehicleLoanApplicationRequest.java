package com.fintech.demo.application.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VehicleLoanApplicationRequest {
    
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
    
    // Vehicle Information
    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;
    
    @NotNull(message = "Vehicle year is required")
    @Min(value = 1900, message = "Invalid vehicle year")
    @Max(value = 2030, message = "Invalid vehicle year")
    private Integer vehicleYear;
    
    @NotBlank(message = "Vehicle make is required")
    private String vehicleMake;
    
    @NotBlank(message = "Vehicle model is required")
    private String vehicleModel;
    
    private String vehicleVIN;
    
    @NotBlank(message = "Vehicle condition is required")
    private String vehicleCondition;
    
    @NotNull(message = "Vehicle price is required")
    @DecimalMin(value = "1000.00", message = "Vehicle price must be at least $1,000")
    private BigDecimal vehiclePrice;
    
    @NotNull(message = "Down payment is required")
    @DecimalMin(value = "0.00", message = "Down payment must be positive")
    private BigDecimal downPayment;
    
    @NotNull(message = "Loan amount is required")
    private BigDecimal loanAmount;
    
    @NotNull(message = "Loan term is required")
    @Min(value = 12, message = "Minimum loan term is 12 months")
    @Max(value = 84, message = "Maximum loan term is 84 months")
    private Integer termMonths;
    
    // Trade-in Information
    private Boolean hasTradeIn;
    private Integer tradeInYear;
    private String tradeInMake;
    private String tradeInModel;
    private String tradeInVIN;
    private BigDecimal tradeInValue;
    private BigDecimal tradeInPayoffAmount;
    
    // Co-applicant Information
    private Boolean hasCoApplicant;
    private String coApplicantFirstName;
    private String coApplicantLastName;
    private String coApplicantSSN;
    private LocalDate coApplicantDateOfBirth;
    private BigDecimal coApplicantAnnualIncome;
    
    private Integer creditScore;
    private String additionalInfo;
}
