import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { User } from '../../../core/models/user.model';

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './user-dashboard.component.html',
  styleUrls: ['./user-dashboard.component.scss']
})
export class UserDashboardComponent implements OnInit {
  user: User | null = null;
  loading = true;
  stats = {
    totalApplications: 0,
    pendingApplications: 0,
    approvedApplications: 0,
    totalAccounts: 0
  };

  quickActions = [
    { title: 'New Application', icon: 'file-text', route: '/applications', description: 'Submit a new application' },
    { title: 'Open Account', icon: 'credit-card', route: '/applications/account-opening', description: 'Open a new account' },
    { title: 'View Transactions', icon: 'list', route: '/transactions', description: 'View transaction history' },
    { title: 'Loan Calculator', icon: 'calculator', route: '/calculators/loan', description: 'Calculate loan payments' }
  ];

  recentActivity: any[] = [];

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadUserData();
    this.loadDashboardStats();
    this.loadRecentActivity();
  }

  private loadUserData(): void {
    this.user = this.authService.getCurrentUser();
  }

  private loadDashboardStats(): void {
    // TODO: Implement API call to fetch user statistics
    // For now, using mock data
    setTimeout(() => {
      this.stats = {
        totalApplications: 5,
        pendingApplications: 2,
        approvedApplications: 3,
        totalAccounts: 2
      };
      this.loading = false;
    }, 500);
  }

  private loadRecentActivity(): void {
    // TODO: Implement API call to fetch recent activity
    this.recentActivity = [
      { type: 'application', status: 'pending', description: 'Home Equity Application', date: new Date() },
      { type: 'transaction', status: 'completed', description: 'Payment Received', date: new Date(Date.now() - 86400000) },
      { type: 'application', status: 'approved', description: 'Credit Card Application', date: new Date(Date.now() - 172800000) }
    ];
  }

  onSignOut(): void {
    if (confirm('Are you sure you want to sign out?')) {
      this.authService.logout();
      this.router.navigate(['/auth/login']);
    }
  }
}
