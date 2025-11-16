import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-mortgage-calculator',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './mortgage-calculator.component.html',
  styleUrls: ['./mortgage-calculator.component.scss']
})
export class MortgageCalculatorComponent {
  calculatorForm: FormGroup;
  monthlyPayment: number = 0;
  totalPayment: number = 0;
  totalInterest: number = 0;
  monthlyPropertyTax: number = 0;
  monthlyInsurance: number = 0;
  totalMonthlyPayment: number = 0;
  calculated: boolean = false;

  constructor(private fb: FormBuilder) {
    this.calculatorForm = this.fb.group({
      homePrice: ['', [Validators.required, Validators.min(50000)]],
      downPayment: ['', [Validators.required, Validators.min(0)]],
      interestRate: ['', [Validators.required, Validators.min(0), Validators.max(15)]],
      loanTerm: ['30', Validators.required],
      propertyTax: ['', [Validators.required, Validators.min(0)]],
      homeInsurance: ['', [Validators.required, Validators.min(0)]]
    });
  }

  calculate(): void {
    if (this.calculatorForm.valid) {
      const homePrice = this.calculatorForm.value.homePrice;
      const downPayment = this.calculatorForm.value.downPayment;
      const principal = homePrice - downPayment;
      const annualRate = this.calculatorForm.value.interestRate / 100;
      const years = parseInt(this.calculatorForm.value.loanTerm);
      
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
      
      this.monthlyPropertyTax = this.calculatorForm.value.propertyTax / 12;
      this.monthlyInsurance = this.calculatorForm.value.homeInsurance / 12;
      this.totalMonthlyPayment = this.monthlyPayment + this.monthlyPropertyTax + this.monthlyInsurance;
      
      this.calculated = true;
    }
  }

  reset(): void {
    this.calculatorForm.reset({ loanTerm: '30' });
    this.monthlyPayment = 0;
    this.totalPayment = 0;
    this.totalInterest = 0;
    this.monthlyPropertyTax = 0;
    this.monthlyInsurance = 0;
    this.totalMonthlyPayment = 0;
    this.calculated = false;
  }

  get loanAmount(): number {
    const homePrice = this.calculatorForm.value.homePrice || 0;
    const downPayment = this.calculatorForm.value.downPayment || 0;
    return homePrice - downPayment;
  }

  get downPaymentPercent(): number {
    const homePrice = this.calculatorForm.value.homePrice || 0;
    const downPayment = this.calculatorForm.value.downPayment || 0;
    return homePrice > 0 ? (downPayment / homePrice) * 100 : 0;
  }
}
