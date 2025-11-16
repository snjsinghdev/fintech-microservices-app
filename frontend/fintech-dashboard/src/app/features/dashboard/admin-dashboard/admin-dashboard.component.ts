import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.scss']
})
export class AdminDashboardComponent implements OnInit {
  loading = true;
  
  systemStats = {
    totalUsers: 0,
    activeApplications: 0,
    pendingReviews: 0,
    totalAccounts: 0,
    totalTransactions: 0,
    systemHealth: 'healthy'
  };

  recentApplications: any[] = [];
  topUsers: any[] = [];

  adminActions = [
    { title: 'Review Applications', icon: '📋', route: '/admin/applications', description: 'Review pending applications', count: 0 },
    { title: 'Form Builder', icon: '📝', route: '/admin/forms', description: 'Create and manage dynamic forms', count: 0 },
    { title: 'Create SuperAdmin', icon: '👤', route: '/admin/create-superadmin', description: 'Create new SuperAdmin user', count: 0 },
    { title: 'User Management', icon: '👥', route: '/admin/users', description: 'Manage system users', count: 0 },
    { title: 'System Settings', icon: '⚙️', route: '/admin/settings', description: 'Configure system', count: 0 },
    { title: 'Reports', icon: '📊', route: '/admin/reports', description: 'View system reports', count: 0 }
  ];

  constructor() {}

  ngOnInit(): void {
    this.loadAdminStats();
    this.loadRecentApplications();
    this.loadTopUsers();
  }

  private loadAdminStats(): void {
    // TODO: Implement API call to fetch admin statistics
    setTimeout(() => {
      this.systemStats = {
        totalUsers: 1247,
        activeApplications: 89,
        pendingReviews: 23,
        totalAccounts: 3456,
        totalTransactions: 12890,
        systemHealth: 'healthy'
      };

      this.adminActions[0].count = this.systemStats.pendingReviews;
      this.adminActions[1].count = this.systemStats.totalUsers;
      
      this.loading = false;
    }, 500);
  }

  private loadRecentApplications(): void {
    // TODO: Implement API call to fetch recent applications
    this.recentApplications = [
      { id: 1, applicant: 'John Doe', type: 'Home Equity', status: 'pending', date: new Date(), amount: 250000 },
      { id: 2, applicant: 'Jane Smith', type: 'Credit Card', status: 'pending', date: new Date(Date.now() - 3600000), amount: 5000 },
      { id: 3, applicant: 'Bob Johnson', type: 'Vehicle Loan', status: 'pending', date: new Date(Date.now() - 7200000), amount: 35000 },
      { id: 4, applicant: 'Alice Williams', type: 'Personal Loan', status: 'pending', date: new Date(Date.now() - 10800000), amount: 15000 }
    ];
  }

  private loadTopUsers(): void {
    // TODO: Implement API call to fetch top users
    this.topUsers = [
      { name: 'John Doe', applications: 5, accounts: 3, status: 'active' },
      { name: 'Jane Smith', applications: 4, accounts: 2, status: 'active' },
      { name: 'Bob Johnson', applications: 3, accounts: 2, status: 'active' }
    ];
  }

  getHealthColor(health: string): string {
    switch (health) {
      case 'healthy':
        return '#48bb78';
      case 'warning':
        return '#ed8936';
      case 'critical':
        return '#f56565';
      default:
        return '#718096';
    }
  }
}
