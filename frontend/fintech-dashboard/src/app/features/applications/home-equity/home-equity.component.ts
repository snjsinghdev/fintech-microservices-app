import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-home-equity',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './home-equity.component.html',
  styleUrls: ['./home-equity.component.scss']
})
export class HomeEquityComponent {
  applicationForm: FormGroup;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private applicationService: ApplicationService,
    private router: Router
  ) {
    this.applicationForm = this.fb.group({
      propertyAddress: ['', Validators.required],
      propertyValue: ['', [Validators.required, Validators.min(1)]],
      currentMortgageBalance: ['', [Validators.required, Validators.min(0)]],
      requestedAmount: ['', [Validators.required, Validators.min(1)]],
      loanPurpose: ['', Validators.required],
      annualIncome: ['', [Validators.required, Validators.min(1)]],
      employmentStatus: ['', Validators.required],
      creditScore: ['', [Validators.required, Validators.min(300), Validators.max(850)]]
    });
  }

  onSubmit(): void {
    if (this.applicationForm.valid) {
      this.loading = true;
      this.errorMessage = '';

      // TODO: Implement API call to submit application
      console.log('Home Equity Application:', this.applicationForm.value);
      
      setTimeout(() => {
        this.router.navigate(['/applications']);
      }, 1000);
    }
  }
}
