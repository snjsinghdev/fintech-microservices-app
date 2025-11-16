package com.fintech.demo.application.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "vehicle_loan_applications")
public class VehicleLoanApplication extends BaseApplication {
    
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
    
    // Vehicle Information
    @Column(nullable = false, name = "vehicle_type")
    private String vehicleType; // NEW, USED
    
    @Column(name = "vehicle_year")
    private Integer vehicleYear;
    
    @Column(name = "vehicle_make")
    private String vehicleMake;
    
    @Column(name = "vehicle_model")
    private String vehicleModel;
    
    @Column(name = "vehicle_vin")
    private String vehicleVIN;
    
    @Column(name = "vehicle_condition")
    private String vehicleCondition;
    
    @Column(nullable = false, name = "vehicle_price")
    private BigDecimal vehiclePrice;
    
    @Column(nullable = false, name = "down_payment")
    private BigDecimal downPayment;
    
    @Column(name = "loan_amount")
    private BigDecimal loanAmount;
    
    @Column(nullable = false, name = "loan_term_months")
    private Integer termMonths;
    
    @Column(name = "interest_rate")
    private BigDecimal interestRate;
    
    @Column(name = "monthly_payment")
    private BigDecimal monthlyPayment;
    
    // Trade-in Information
    @Column(name = "has_trade_in")
    private Boolean hasTradeIn;
    
    @Column(name = "trade_in_year")
    private Integer tradeInYear;
    
    @Column(name = "trade_in_make")
    private String tradeInMake;
    
    @Column(name = "trade_in_model")
    private String tradeInModel;
    
    @Column(name = "trade_in_vin")
    private String tradeInVIN;
    
    @Column(name = "trade_in_value")
    private BigDecimal tradeInValue;
    
    @Column(name = "trade_in_payoff_amount")
    private BigDecimal tradeInPayoffAmount;
    
    // Co-applicant Information
    @Column(name = "has_co_applicant")
    private Boolean hasCoApplicant;
    
    @Column(name = "co_applicant_first_name")
    private String coApplicantFirstName;
    
    @Column(name = "co_applicant_last_name")
    private String coApplicantLastName;
    
    @Column(name = "co_applicant_ssn")
    private String coApplicantSSN;
    
    @Column(name = "co_applicant_date_of_birth")
    private LocalDate coApplicantDateOfBirth;
    
    @Column(name = "co_applicant_annual_income")
    private BigDecimal coApplicantAnnualIncome;
    
    @Column(length = 2000)
    private String additionalInfo;
    
    @Column(length = 2000)
    private String reviewNotes;
}
