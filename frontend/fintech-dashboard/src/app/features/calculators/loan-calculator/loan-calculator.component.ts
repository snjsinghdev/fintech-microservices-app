import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-loan-calculator',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './loan-calculator.component.html',
  styleUrls: ['./loan-calculator.component.scss']
})
export class LoanCalculatorComponent {
  calculatorForm: FormGroup;
  monthlyPayment: number = 0;
  totalPayment: number = 0;
  totalInterest: number = 0;
  calculated: boolean = false;

  constructor(private fb: FormBuilder) {
    this.calculatorForm = this.fb.group({
      loanAmount: ['', [Validators.required, Validators.min(1000)]],
      interestRate: ['', [Validators.required, Validators.min(0), Validators.max(30)]],
      loanTerm: ['', [Validators.required, Validators.min(1), Validators.max(30)]],
      loanType: ['monthly', Validators.required]
    });
  }

  calculate(): void {
    if (this.calculatorForm.valid) {
      const principal = this.calculatorForm.value.loanAmount;
      const annualRate = this.calculatorForm.value.interestRate / 100;
      const years = this.calculatorForm.value.loanTerm;
      
      const monthlyRate = annualRate / 12;
      const numPayments = years * 12;

      if (monthlyRate === 0) {
        this.monthlyPayment = principal / numPayments;
      } else {
        this.monthlyPayment = principal * (monthlyRate * Math.pow(1 + monthlyRate, numPayments)) / 
                             (Math.pow(1 + monthlyRate, numPayments) - 1);
      }

      this.totalPayment = this.monthlyPayment * numPayments;
      this.totalInterest = this.totalPayment - principal;
      this.calculated = true;
    }
  }

  reset(): void {
    this.calculatorForm.reset({ loanType: 'monthly' });
    this.monthlyPayment = 0;
    this.totalPayment = 0;
    this.totalInterest = 0;
    this.calculated = false;
  }
}
