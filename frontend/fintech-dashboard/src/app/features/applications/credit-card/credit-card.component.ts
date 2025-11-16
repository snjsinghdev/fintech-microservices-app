import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-credit-card',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './credit-card.component.html',
  styleUrls: ['./credit-card.component.scss']
})
export class CreditCardComponent {
  applicationForm: FormGroup;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private applicationService: ApplicationService,
    private router: Router
  ) {
    this.applicationForm = this.fb.group({
      cardType: ['', Validators.required],
      requestedCreditLimit: ['', [Validators.required, Validators.min(500)]],
      annualIncome: ['', [Validators.required, Validators.min(1)]],
      employmentStatus: ['', Validators.required],
      housingStatus: ['', Validators.required],
      monthlyHousingPayment: ['', [Validators.required, Validators.min(0)]],
      creditScore: ['', [Validators.required, Validators.min(300), Validators.max(850)]]
    });
  }

  onSubmit(): void {
    if (this.applicationForm.valid) {
      this.loading = true;
      this.errorMessage = '';

      // TODO: Implement API call to submit application
      console.log('Credit Card Application:', this.applicationForm.value);
      
      setTimeout(() => {
        this.router.navigate(['/applications']);
      }, 1000);
    }
  }
}
