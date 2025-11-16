import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-application-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './application-list.component.html',
  styleUrls: ['./application-list.component.scss']
})
export class ApplicationListComponent implements OnInit {
  applications: any[] = [];
  loading = true;

  applicationTypes = [
    { name: 'Home Equity Loan', route: '/applications/home-equity', icon: '', description: 'Borrow against your home equity' },
    { name: 'Credit Card', route: '/applications/credit-card', icon: '', description: 'Apply for a new credit card' },
    { name: 'Vehicle Loan', route: '/applications/vehicle-loan', icon: '', description: 'Finance your vehicle purchase' },
    { name: 'Personal Loan', route: '/applications/personal-loan', icon: '', description: 'Get a personal loan' },
    { name: 'Account Opening', route: '/applications/account-opening', icon: '', description: 'Open a new bank account' }
  ];

  constructor(private applicationService: ApplicationService) {}

  ngOnInit(): void {
    this.loadApplications();
  }

  private loadApplications(): void {
    setTimeout(() => {
      this.applications = [
        { id: 1, type: 'HOME_EQUITY', amount: 250000, status: 'PENDING', submittedDate: new Date() },
        { id: 2, type: 'CREDIT_CARD', amount: 5000, status: 'APPROVED', submittedDate: new Date(Date.now() - 86400000) },
        { id: 3, type: 'VEHICLE_LOAN', amount: 35000, status: 'UNDER_REVIEW', submittedDate: new Date(Date.now() - 172800000) }
      ];
      this.loading = false;
    }, 500);
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':
        return 'status-pending';
      case 'UNDER_REVIEW':
        return 'status-review';
      case 'APPROVED':
        return 'status-approved';
      case 'REJECTED':
        return 'status-rejected';
      default:
        return '';
    }
  }

  formatApplicationType(type: string): string {
    return type.replace(/_/g, ' ').replace(/\b\w/g, l => l.toUpperCase());
  }
}
