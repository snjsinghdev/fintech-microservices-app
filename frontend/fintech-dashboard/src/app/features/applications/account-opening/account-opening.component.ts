import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { Store } from '@ngrx/store';
import { DynamicFormComponent } from '../../../shared/components/dynamic-form/dynamic-form.component';
import * as ApplicationActions from '../../../store/applications/application.actions';

@Component({
  selector: 'app-account-opening',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    DynamicFormComponent
  ],
  template: `
    <div class="account-opening-container">
      <mat-card>
        <mat-card-header>
          <mat-card-title>Open a New Account</mat-card-title>
          <mat-card-subtitle>
            Choose from savings, checking, or money market accounts
          </mat-card-subtitle>
        </mat-card-header>
        
        <mat-card-content>
          <app-dynamic-form
            formType="account-opening"
            [initialModel]="initialModel"
            submitButtonText="Submit Application"
            (formSubmit)="onFormSubmit($event)"
            (formCancel)="onFormCancel()">
          </app-dynamic-form>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .account-opening-container {
      padding: 24px;
      max-width: 1200px;
      margin: 0 auto;
    }
    
    mat-card {
      margin-bottom: 24px;
    }
    
    mat-card-header {
      margin-bottom: 24px;
    }
  `]
})
export class AccountOpeningComponent implements OnInit {
  initialModel: any = {};
  
  constructor(
    private store: Store,
    private router: Router
  ) {}
  
  ngOnInit(): void {
    // You can pre-populate form fields if needed
    this.initialModel = {
      country: 'USA',
      residenceType: 'Own',
      paperlessStatements: true,
      debitCard: true
    };
  }
  
  onFormSubmit(formData: any): void {
    // Transform the form data to match backend API structure
    const application = this.transformFormData(formData);
    
    // Dispatch NgRx action to submit application
    this.store.dispatch(
      ApplicationActions.submitApplication({ 
        applicationType: 'account-opening',
        data: application
      })
    );
    
    // Navigate to applications list
    this.router.navigate(['/applications']);
  }
  
  onFormCancel(): void {
    this.router.navigate(['/dashboard']);
  }
  
  private transformFormData(formData: any): any {
    // Transform formly data to backend API format
    const fullName = formData.applicantName?.split(' ') || ['', ''];
    
    return {
      // Personal Info
      firstName: fullName[0],
      lastName: fullName.slice(1).join(' ') || fullName[0],
      dateOfBirth: formData.dateOfBirth,
      ssn: formData.ssn,
      email: formData.email,
      phoneNumber: formData.phoneNumber,
      streetAddress: formData.streetAddress,
      city: formData.city,
      state: formData.state,
      zipCode: formData.zipCode,
      country: formData.country || 'USA',
      residenceType: formData.residenceType || 'Own',
      yearsAtAddress: formData.yearsAtAddress || 1,
      monthsAtAddress: formData.monthsAtAddress || 0,
      employmentStatus: formData.employmentStatus,
      employer: formData.employerName,
      occupation: formData.jobTitle,
      yearsEmployed: formData.yearsAtJob || 0,
      monthsEmployed: 0,
      annualIncome: formData.annualIncome,
      
      // Account Details
      accountType: formData.accountType,
      initialDeposit: formData.initialDeposit,
      purposeOfAccount: 'Personal Banking',
      additionalServices: formData.debitCard ? ['Debit Card'] : [],
      
      // Joint Applicant
      isJointAccount: formData.isJointAccount || false,
      jointApplicantFirstName: formData.jointApplicantName?.split(' ')[0],
      jointApplicantLastName: formData.jointApplicantName?.split(' ').slice(1).join(' '),
      jointApplicantSSN: formData.jointApplicantSSN,
      jointApplicantDateOfBirth: formData.jointApplicantDateOfBirth
    };
  }
}
