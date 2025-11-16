import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/dashboard',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./features/dashboard/user-dashboard/user-dashboard.component').then(m => m.UserDashboardComponent)
  },
  {
    path: 'admin',
    canActivate: [roleGuard],
    data: { roles: ['ADMIN', 'MANAGER', 'SUPERADMIN'] },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./features/dashboard/admin-dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent)
      },
      {
        path: 'applications',
        loadComponent: () => import('./features/admin/application-review/application-review.component').then(m => m.ApplicationReviewComponent)
      },
      {
        path: 'forms',
        loadComponent: () => import('./features/admin/form-builder/form-builder.component').then(m => m.FormBuilderComponent)
      },
      {
        path: 'forms/:formId',
        loadComponent: () => import('./features/admin/form-builder/form-editor/form-editor.component').then(m => m.FormEditorComponent)
      },
      {
        path: 'create-superadmin',
        loadComponent: () => import('./features/admin/user-management/create-superadmin/create-superadmin.component').then(m => m.CreateSuperadminComponent)
      }
    ]
  },
  {
    path: 'applications',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () => import('./features/applications/application-list/application-list.component').then(m => m.ApplicationListComponent)
      },
      {
        path: 'account-opening',
        loadComponent: () => import('./shared/components/multi-page-form-container/multi-page-form-container.component').then(m => m.MultiPageFormContainerComponent),
        data: { formType: 'ACCOUNT_OPENING' }
      },
      {
        path: 'personal-loan',
        loadComponent: () => import('./shared/components/multi-page-form-container/multi-page-form-container.component').then(m => m.MultiPageFormContainerComponent),
        data: { formType: 'PERSONAL_LOAN' }
      },
      {
        path: 'credit-card',
        loadComponent: () => import('./shared/components/multi-page-form-container/multi-page-form-container.component').then(m => m.MultiPageFormContainerComponent),
        data: { formType: 'CREDIT_CARD' }
      },
      {
        path: 'vehicle-loan',
        loadComponent: () => import('./features/applications/vehicle-loan/vehicle-loan.component').then(m => m.VehicleLoanComponent)
      },
      {
        path: 'home-equity',
        loadComponent: () => import('./features/applications/home-equity/home-equity.component').then(m => m.HomeEquityComponent)
      },
      {
        path: 'status/:id',
        loadComponent: () => import('./features/applications/application-status/application-status.component').then(m => m.ApplicationStatusComponent)
      }
    ]
  },
  {
    path: 'transactions',
    canActivate: [authGuard],
    loadComponent: () => import('./features/transactions/transaction-list/transaction-list.component').then(m => m.TransactionListComponent)
  },
  {
    path: 'calculators',
    children: [
      {
        path: 'loan',
        loadComponent: () => import('./features/calculators/loan-calculator/loan-calculator.component').then(m => m.LoanCalculatorComponent)
      },
      {
        path: 'mortgage',
        loadComponent: () => import('./features/calculators/mortgage-calculator/mortgage-calculator.component').then(m => m.MortgageCalculatorComponent)
      }
    ]
  },
  {
    path: '**',
    redirectTo: '/dashboard'
  }
];
