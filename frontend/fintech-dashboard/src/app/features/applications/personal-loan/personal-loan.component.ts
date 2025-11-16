import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatStepperModule } from '@angular/material/stepper';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatCardModule } from '@angular/material/card';
import { MatRadioModule } from '@angular/material/radio';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-personal-loan',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatStepperModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatCheckboxModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatCardModule,
    MatRadioModule
  ],
  templateUrl: './personal-loan.component.html',
  styleUrls: ['./personal-loan.component.scss']
})
export class PersonalLoanComponent implements OnInit {
  personalInfoForm!: FormGroup;
  financialInfoForm!: FormGroup;
  loanDetailsForm!: FormGroup;
  
  isSubmitting = false;
  
  loanPurposes = [
    'Debt Consolidation',
    'Home Improvement',
    'Medical Expenses',
    'Wedding',
    'Vacation',
    'Moving/Relocation',
    'Business',
    'Education',
    'Other'
  ];
  
  loanTerms = [12, 24, 36, 48, 60];
  collateralTypes = ['Real Estate', 'Vehicle', 'Savings Account', 'Investment Account', 'Other'];
  employmentStatuses = ['Employed', 'Self-Employed', 'Retired', 'Student'];
  states = ['AL', 'AK', 'AZ', 'AR', 'CA', 'CO', 'CT', 'DE', 'FL', 'GA', 'HI', 'ID', 'IL', 'IN', 'IA', 'KS', 'KY', 'LA', 'ME', 'MD', 'MA', 'MI', 'MN', 'MS', 'MO', 'MT', 'NE', 'NV', 'NH', 'NJ', 'NM', 'NY', 'NC', 'ND', 'OH', 'OK', 'OR', 'PA', 'RI', 'SC', 'SD', 'TN', 'TX', 'UT', 'VT', 'VA', 'WA', 'WV', 'WI', 'WY'];
  
  constructor(
    private fb: FormBuilder,
    private applicationService: ApplicationService,
    private router: Router
  ) {}
  
  ngOnInit(): void {
    this.initializeForms();
  }
  
  initializeForms(): void {
    // Personal Information Form
    this.personalInfoForm = this.fb.group({
      applicantName: ['', [Validators.required, Validators.minLength(3)]],
      dateOfBirth: ['', Validators.required],
      ssn: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{2}-\d{4}$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{3}-\d{4}$/)]],
      streetAddress: ['', Validators.required],
      city: ['', Validators.required],
      state: ['', Validators.required],
      zipCode: ['', [Validators.required, Validators.pattern(/^\d{5}$/)]],
      employmentStatus: ['', Validators.required],
      employerName: [''],
      jobTitle: [''],
      yearsAtJob: [0, [Validators.min(0)]],
      annualIncome: [0, [Validators.required, Validators.min(0)]]
    });
    
    // Financial Information Form
    this.financialInfoForm = this.fb.group({
      creditScore: [0, [Validators.min(300), Validators.max(850)]],
      monthlyHousingPayment: [0, [Validators.required, Validators.min(0)]],
      otherMonthlyDebtPayments: [0, [Validators.required, Validators.min(0)]],
      hasBankruptcy: [false],
      hasForeclosure: [false]
    });
    
    // Loan Details Form
    this.loanDetailsForm = this.fb.group({
      loanAmount: [0, [Validators.required, Validators.min(1000), Validators.max(100000)]],
      loanPurpose: ['', Validators.required],
      loanTerm: [36, Validators.required],
      hasCollateral: [false],
      collateralType: [''],
      collateralValue: [0],
      estimatedInterestRate: [{ value: 0, disabled: true }],
      estimatedMonthlyPayment: [{ value: 0, disabled: true }],
      debtToIncomeRatio: [{ value: 0, disabled: true }]
    });
    
    // Update validators based on collateral selection
    this.loanDetailsForm.get('hasCollateral')?.valueChanges.subscribe((hasCollateral: any) => {
      const collateralTypeControl = this.loanDetailsForm.get('collateralType');
      const collateralValueControl = this.loanDetailsForm.get('collateralValue');
      
      if (hasCollateral) {
        collateralTypeControl?.setValidators([Validators.required]);
        collateralValueControl?.setValidators([Validators.required, Validators.min(1)]);
      } else {
        collateralTypeControl?.clearValidators();
        collateralValueControl?.clearValidators();
      }
      
      collateralTypeControl?.updateValueAndValidity();
      collateralValueControl?.updateValueAndValidity();
    });
    
    // Subscribe to changes for calculations
    this.loanDetailsForm.get('loanAmount')?.valueChanges.subscribe(() => {
      this.calculateLoanDetails();
    });
    
    this.loanDetailsForm.get('loanTerm')?.valueChanges.subscribe(() => {
      this.calculateLoanDetails();
    });
    
    this.financialInfoForm.valueChanges.subscribe(() => {
      this.calculateDebtToIncomeRatio();
    });
    
    this.personalInfoForm.get('annualIncome')?.valueChanges.subscribe(() => {
      this.calculateDebtToIncomeRatio();
    });
  }
  
  calculateLoanDetails(): void {
    const loanAmount = this.loanDetailsForm.get('loanAmount')?.value || 0;
    const loanTerm = this.loanDetailsForm.get('loanTerm')?.value || 36;
    const hasCollateral = this.loanDetailsForm.get('hasCollateral')?.value;
    const creditScore = this.financialInfoForm.get('creditScore')?.value || 650;
    
    // Estimate interest rate based on credit score and collateral
    let interestRate = 12.0; // Base rate
    
    if (creditScore >= 750) {
      interestRate = 7.5;
    } else if (creditScore >= 700) {
      interestRate = 9.0;
    } else if (creditScore >= 650) {
      interestRate = 11.0;
    } else if (creditScore >= 600) {
      interestRate = 14.0;
    } else {
      interestRate = 18.0;
    }
    
    // Discount for collateral
    if (hasCollateral) {
      interestRate -= 2.0;
    }
    
    this.loanDetailsForm.patchValue({ estimatedInterestRate: interestRate });
    
    // Calculate monthly payment
    const monthlyRate = (interestRate / 100) / 12;
    const monthlyPayment = loanAmount * 
      (monthlyRate * Math.pow(1 + monthlyRate, loanTerm)) / 
      (Math.pow(1 + monthlyRate, loanTerm) - 1);
    
    this.loanDetailsForm.patchValue({ 
      estimatedMonthlyPayment: isNaN(monthlyPayment) ? 0 : monthlyPayment 
    });
  }
  
  calculateDebtToIncomeRatio(): void {
    const annualIncome = this.personalInfoForm.get('annualIncome')?.value || 0;
    const monthlyIncome = annualIncome / 12;
    
    const housingPayment = this.financialInfoForm.get('monthlyHousingPayment')?.value || 0;
    const otherDebts = this.financialInfoForm.get('otherMonthlyDebtPayments')?.value || 0;
    const loanPayment = this.loanDetailsForm.get('estimatedMonthlyPayment')?.value || 0;
    
    const totalMonthlyDebt = housingPayment + otherDebts + loanPayment;
    const dti = monthlyIncome > 0 ? (totalMonthlyDebt / monthlyIncome) * 100 : 0;
    
    this.loanDetailsForm.patchValue({ debtToIncomeRatio: dti });
  }
  
  getDTIStatus(): string {
    const dti = this.loanDetailsForm.get('debtToIncomeRatio')?.value || 0;
    if (dti <= 36) return 'Excellent';
    if (dti <= 43) return 'Good';
    if (dti <= 50) return 'Fair';
    return 'Poor';
  }
  
  getDTIStatusClass(): string {
    const dti = this.loanDetailsForm.get('debtToIncomeRatio')?.value || 0;
    if (dti <= 36) return 'status-excellent';
    if (dti <= 43) return 'status-good';
    if (dti <= 50) return 'status-fair';
    return 'status-poor';
  }
  
  onSubmit(): void {
    if (this.personalInfoForm.valid && 
        this.financialInfoForm.valid && 
        this.loanDetailsForm.valid) {
      
      this.isSubmitting = true;
      
      const application = {
        // Personal Info
        applicantName: this.personalInfoForm.value.applicantName,
        dateOfBirth: this.formatDate(this.personalInfoForm.value.dateOfBirth),
        ssn: this.personalInfoForm.value.ssn,
        email: this.personalInfoForm.value.email,
        phoneNumber: this.personalInfoForm.value.phoneNumber,
        streetAddress: this.personalInfoForm.value.streetAddress,
        city: this.personalInfoForm.value.city,
        state: this.personalInfoForm.value.state,
        zipCode: this.personalInfoForm.value.zipCode,
        employmentStatus: this.personalInfoForm.value.employmentStatus,
        employerName: this.personalInfoForm.value.employerName,
        jobTitle: this.personalInfoForm.value.jobTitle,
        yearsAtJob: this.personalInfoForm.value.yearsAtJob,
        annualIncome: this.personalInfoForm.value.annualIncome,
        
        // Financial Info
        creditScore: this.financialInfoForm.value.creditScore,
        monthlyHousingPayment: this.financialInfoForm.value.monthlyHousingPayment,
        otherMonthlyDebtPayments: this.financialInfoForm.value.otherMonthlyDebtPayments,
        hasBankruptcy: this.financialInfoForm.value.hasBankruptcy,
        hasForeclosure: this.financialInfoForm.value.hasForeclosure,
        
        // Loan Details
        loanAmount: this.loanDetailsForm.value.loanAmount,
        loanPurpose: this.loanDetailsForm.value.loanPurpose,
        loanTerm: this.loanDetailsForm.value.loanTerm,
        hasCollateral: this.loanDetailsForm.value.hasCollateral,
        collateralType: this.loanDetailsForm.value.collateralType,
        collateralValue: this.loanDetailsForm.value.collateralValue
      };
      
      this.applicationService.submitPersonalLoanApplication(application).subscribe({
        next: (response: any) => {
          this.isSubmitting = false;
          alert(`Application submitted successfully! Application Number: ${response.applicationNumber}`);
          this.router.navigate(['/applications']);
        },
        error: (error: any) => {
          this.isSubmitting = false;
          alert('Failed to submit application. Please try again.');
          console.error(error);
        }
      });
    }
  }
  
  private formatDate(date: Date): string {
    if (!date) return '';
    const d = new Date(date);
    return d.toISOString().split('T')[0];
  }
}
