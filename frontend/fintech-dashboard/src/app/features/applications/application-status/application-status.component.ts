import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApplicationService } from '../../../core/services/application.service';

@Component({
  selector: 'app-application-status',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './application-status.component.html',
  styleUrls: ['./application-status.component.scss']
})
export class ApplicationStatusComponent implements OnInit {
  applicationId: string = '';
  application: any = null;
  loading = true;
  
  statusSteps = [
    { status: 'SUBMITTED', label: 'Submitted', icon: '📝', completed: false },
    { status: 'UNDER_REVIEW', label: 'Under Review', icon: '🔍', completed: false },
    { status: 'APPROVED', label: 'Approved', icon: '✅', completed: false }
  ];

  constructor(
    private route: ActivatedRoute,
    private applicationService: ApplicationService
  ) {}

  ngOnInit(): void {
    this.applicationId = this.route.snapshot.paramMap.get('id') || '';
    this.loadApplication();
  }

  private loadApplication(): void {
    // TODO: Implement API call to fetch application details
    setTimeout(() => {
      this.application = {
        id: this.applicationId,
        type: 'HOME_EQUITY',
        applicantName: 'John Doe',
        amount: 250000,
        status: 'UNDER_REVIEW',
        submittedDate: new Date(Date.now() - 172800000),
        reviewDate: null,
        comments: 'Your application is currently under review. We will notify you once a decision has been made.',
        documents: [
          { name: 'Application Form', status: 'received', date: new Date(Date.now() - 172800000) },
          { name: 'Income Verification', status: 'received', date: new Date(Date.now() - 172800000) },
          { name: 'Credit Report', status: 'pending', date: null }
        ]
      };

      // Update status steps
      this.updateStatusSteps(this.application.status);
      this.loading = false;
    }, 500);
  }

  private updateStatusSteps(currentStatus: string): void {
    const statusOrder = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED'];
    const currentIndex = statusOrder.indexOf(currentStatus);

    this.statusSteps.forEach((step, index) => {
      step.completed = index <= currentIndex;
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':
      case 'SUBMITTED':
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
