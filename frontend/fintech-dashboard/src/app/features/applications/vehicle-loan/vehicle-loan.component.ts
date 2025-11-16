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
import { ApplicationService } from '../../../core/services/application.service';
import { VehicleLoanApplicationRequest } from '../../../core/models/application.model';

@Component({
  selector: 'app-vehicle-loan',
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
    MatCardModule
  ],
  templateUrl: './vehicle-loan.component.html',
  styleUrls: ['./vehicle-loan.component.scss']
})
export class VehicleLoanComponent implements OnInit {
  personalInfoForm!: FormGroup;
  vehicleInfoForm!: FormGroup;
  loanDetailsForm!: FormGroup;
  coApplicantForm!: FormGroup;
  
  isSubmitting = false;
  
  vehicleTypes = ['Car', 'Truck', 'SUV', 'Van', 'Motorcycle'];
  vehicleConditions = ['New', 'Used', 'Certified Pre-Owned'];
  loanTerms = [36, 48, 60, 72, 84];
  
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
      firstName: ['', [Validators.required, Validators.minLength(2)]],
      lastName: ['', [Validators.required, Validators.minLength(2)]],
      middleName: [''],
      dateOfBirth: ['', Validators.required],
      ssn: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{2}-\d{4}$/)]],
      email: ['', [Validators.required, Validators.email]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\d{3}-\d{3}-\d{4}$/)]],
      streetAddress: ['', Validators.required],
      city: ['', Validators.required],
      state: ['', Validators.required],
      zipCode: ['', [Validators.required, Validators.pattern(/^\d{5}$/)]],
      country: ['USA', Validators.required],
      residenceType: ['', Validators.required],
      yearsAtAddress: [0, [Validators.required, Validators.min(0)]],
      monthsAtAddress: [0, [Validators.required, Validators.min(0), Validators.max(11)]],
      employmentStatus: ['', Validators.required],
      employer: [''],
      occupation: [''],
      yearsEmployed: [0],
      monthsEmployed: [0],
      annualIncome: [0, [Validators.required, Validators.min(0)]]
    });
    
    // Vehicle Information Form
    this.vehicleInfoForm = this.fb.group({
      vehicleType: ['', Validators.required],
      vehicleYear: [new Date().getFullYear(), [Validators.required, Validators.min(1900)]],
      vehicleMake: ['', Validators.required],
      vehicleModel: ['', Validators.required],
      vehicleVIN: ['', Validators.pattern(/^[A-HJ-NPR-Z0-9]{17}$/)],
      vehicleCondition: ['', Validators.required],
      vehiclePrice: [0, [Validators.required, Validators.min(1)]],
      downPayment: [0, [Validators.required, Validators.min(0)]],
      hasTradeIn: [false],
      tradeInYear: [null],
      tradeInMake: [''],
      tradeInModel: [''],
      tradeInVIN: [''],
      tradeInValue: [0],
      tradeInPayoffAmount: [0]
    });
    
    // Loan Details Form
    this.loanDetailsForm = this.fb.group({
      loanAmount: [{ value: 0, disabled: true }],
      termMonths: [60, Validators.required],
      estimatedInterestRate: [{ value: 0, disabled: true }],
      estimatedMonthlyPayment: [{ value: 0, disabled: true }]
    });
    
    // Co-Applicant Form
    this.coApplicantForm = this.fb.group({
      hasCoApplicant: [false],
      coApplicantFirstName: [''],
      coApplicantLastName: [''],
      coApplicantSSN: [''],
      coApplicantDateOfBirth: [''],
      coApplicantAnnualIncome: [0]
    });
    
    // Subscribe to vehicle price and down payment changes
    this.vehicleInfoForm.get('vehiclePrice')?.valueChanges.subscribe(() => {
      this.calculateLoanAmount();
    });
    
    this.vehicleInfoForm.get('downPayment')?.valueChanges.subscribe(() => {
      this.calculateLoanAmount();
    });
    
    this.vehicleInfoForm.get('hasTradeIn')?.valueChanges.subscribe(() => {
      this.calculateLoanAmount();
    });
    
    this.vehicleInfoForm.get('tradeInValue')?.valueChanges.subscribe(() => {
      this.calculateLoanAmount();
    });
    
    this.vehicleInfoForm.get('tradeInPayoffAmount')?.valueChanges.subscribe(() => {
      this.calculateLoanAmount();
    });
    
    this.loanDetailsForm.get('termMonths')?.valueChanges.subscribe(() => {
      this.calculateMonthlyPayment();
    });
  }
  
  calculateLoanAmount(): void {
    const vehiclePrice = this.vehicleInfoForm.get('vehiclePrice')?.value || 0;
    const downPayment = this.vehicleInfoForm.get('downPayment')?.value || 0;
    const hasTradeIn = this.vehicleInfoForm.get('hasTradeIn')?.value;
    const tradeInValue = hasTradeIn ? (this.vehicleInfoForm.get('tradeInValue')?.value || 0) : 0;
    const tradeInPayoff = hasTradeIn ? (this.vehicleInfoForm.get('tradeInPayoffAmount')?.value || 0) : 0;
    
    const tradeInEquity = tradeInValue - tradeInPayoff;
    const loanAmount = vehiclePrice - downPayment - tradeInEquity;
    
    this.loanDetailsForm.patchValue({ loanAmount: Math.max(0, loanAmount) });
    this.calculateMonthlyPayment();
  }
  
  calculateMonthlyPayment(): void {
    const loanAmount = this.loanDetailsForm.get('loanAmount')?.value || 0;
    const termMonths = this.loanDetailsForm.get('termMonths')?.value || 60;
    
    // Simple interest rate estimation based on loan amount and term
    let interestRate = 5.5; // Base rate
    if (loanAmount > 50000) interestRate += 0.5;
    if (termMonths > 60) interestRate += 0.5;
    
    this.loanDetailsForm.patchValue({ estimatedInterestRate: interestRate });
    
    // Calculate monthly payment
    const monthlyRate = (interestRate / 100) / 12;
    const monthlyPayment = loanAmount * 
      (monthlyRate * Math.pow(1 + monthlyRate, termMonths)) / 
      (Math.pow(1 + monthlyRate, termMonths) - 1);
    
    this.loanDetailsForm.patchValue({ 
      estimatedMonthlyPayment: isNaN(monthlyPayment) ? 0 : monthlyPayment 
    });
  }
  
  onSubmit(): void {
    if (this.personalInfoForm.valid && 
        this.vehicleInfoForm.valid && 
        this.loanDetailsForm.valid && 
        this.coApplicantForm.valid) {
      
      this.isSubmitting = true;
      
      const application: VehicleLoanApplicationRequest = {
        // Personal Info
        ...this.personalInfoForm.value,
        dateOfBirth: this.formatDate(this.personalInfoForm.value.dateOfBirth),
        
        // Vehicle Info
        ...this.vehicleInfoForm.value,
        loanAmount: this.loanDetailsForm.get('loanAmount')?.value,
        termMonths: this.loanDetailsForm.get('termMonths')?.value,
        
        // Co-Applicant
        ...this.coApplicantForm.value,
        coApplicantDateOfBirth: this.coApplicantForm.value.coApplicantDateOfBirth 
          ? this.formatDate(this.coApplicantForm.value.coApplicantDateOfBirth) 
          : undefined
      };
      
      this.applicationService.submitVehicleLoanApplication(application).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          alert(`Application submitted successfully! Application Number: ${response.applicationNumber}`);
          this.router.navigate(['/applications/status', response.id]);
        },
        error: (error) => {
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
