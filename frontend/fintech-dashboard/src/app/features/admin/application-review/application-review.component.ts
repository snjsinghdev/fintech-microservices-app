import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-application-review',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './application-review.component.html',
  styleUrls: ['./application-review.component.scss']
})
export class ApplicationReviewComponent implements OnInit {
  applications: any[] = [];
  filteredApplications: any[] = [];
  loading = true;
  selectedStatus = 'all';
  searchTerm = '';

  statusOptions = [
    { value: 'all', label: 'All' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'UNDER_REVIEW', label: 'Under Review' },
    { value: 'APPROVED', label: 'Approved' },
    { value: 'REJECTED', label: 'Rejected' }
  ];

  constructor(private applicationService: ApplicationService) {}

  ngOnInit(): void {
    this.loadApplications();
  }

  private loadApplications(): void {
    // TODO: Implement API call to fetch applications
    setTimeout(() => {
      this.applications = [
        {
          id: 1,
          applicantName: 'John Doe',
          type: 'HOME_EQUITY',
          amount: 250000,
          status: 'PENDING',
          submittedDate: new Date(Date.now() - 86400000),
          reviewDate: null
        },
        {
          id: 2,
          applicantName: 'Jane Smith',
          type: 'CREDIT_CARD',
          amount: 5000,
          status: 'UNDER_REVIEW',
          submittedDate: new Date(Date.now() - 172800000),
          reviewDate: null
        },
        {
          id: 3,
          applicantName: 'Bob Johnson',
          type: 'VEHICLE_LOAN',
          amount: 35000,
          status: 'PENDING',
          submittedDate: new Date(Date.now() - 259200000),
          reviewDate: null
        },
        {
          id: 4,
          applicantName: 'Alice Williams',
          type: 'PERSONAL_LOAN',
          amount: 15000,
          status: 'APPROVED',
          submittedDate: new Date(Date.now() - 345600000),
          reviewDate: new Date(Date.now() - 86400000)
        },
        {
          id: 5,
          applicantName: 'Charlie Brown',
          type: 'HOME_EQUITY',
          amount: 300000,
          status: 'REJECTED',
          submittedDate: new Date(Date.now() - 432000000),
          reviewDate: new Date(Date.now() - 172800000)
        }
      ];
      this.filteredApplications = [...this.applications];
      this.loading = false;
    }, 500);
  }

  filterApplications(): void {
    this.filteredApplications = this.applications.filter(app => {
      const matchesStatus = this.selectedStatus === 'all' || app.status === this.selectedStatus;
      const matchesSearch = !this.searchTerm || 
        app.applicantName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        app.type.toLowerCase().includes(this.searchTerm.toLowerCase());
      return matchesStatus && matchesSearch;
    });
  }

  onStatusChange(): void {
    this.filterApplications();
  }

  onSearch(): void {
    this.filterApplications();
  }

  approveApplication(id: number): void {
    const app = this.applications.find(a => a.id === id);
    if (app) {
      app.status = 'APPROVED';
      app.reviewDate = new Date();
      this.filterApplications();
      // TODO: Implement API call to approve application
    }
  }

  rejectApplication(id: number): void {
    const app = this.applications.find(a => a.id === id);
    if (app) {
      app.status = 'REJECTED';
      app.reviewDate = new Date();
      this.filterApplications();
      // TODO: Implement API call to reject application
    }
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
