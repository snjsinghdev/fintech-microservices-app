# FinTech Dashboard - Angular Frontend

Complete Angular 17+ application with banking application workflows.

## 🎯 Features

### Core Features
- User authentication with JWT
- Role-based access control
- Responsive dashboard
- Real-time notifications
- Transaction management
- Account management

### Banking Applications 🆕
- Account Opening Applications
- Vehicle Loan Applications
- Personal Loan Applications
- Home Equity Loan Applications
- Credit Card Applications
- Application Status Tracking
- Document Upload
- Financial Calculators

## 📁 Project Structure

```
src/
├── app/
│   ├── core/
│   │   ├── guards/
│   │   │   ├── auth.guard.ts
│   │   │   └── role.guard.ts
│   │   ├── interceptors/
│   │   │   ├── auth.interceptor.ts
│   │   │   ├── error.interceptor.ts
│   │   │   └── loading.interceptor.ts
│   │   ├── services/
│   │   │   ├── auth.service.ts
│   │   │   ├── api.service.ts
│   │   │   └── notification.service.ts
│   │   └── models/
│   │       ├── user.model.ts
│   │       ├── transaction.model.ts
│   │       └── application.model.ts
│   │
│   ├── features/
│   │   ├── auth/
│   │   │   ├── login/
│   │   │   └── register/
│   │   │
│   │   ├── dashboard/
│   │   │   ├── user-dashboard/
│   │   │   └── admin-dashboard/
│   │   │
│   │   ├── transactions/
│   │   │   ├── transaction-list/
│   │   │   ├── transaction-detail/
│   │   │   └── transaction-export/
│   │   │
│   │   ├── applications/
│   │   │   ├── application-list/
│   │   │   ├── account-opening/
│   │   │   │   ├── personal-info-step/
│   │   │   │   ├── account-type-step/
│   │   │   │   └── review-step/
│   │   │   ├── vehicle-loan/
│   │   │   │   ├── personal-info-step/
│   │   │   │   ├── vehicle-info-step/
│   │   │   │   ├── loan-details-step/
│   │   │   │   └── review-step/
│   │   │   ├── personal-loan/
│   │   │   │   ├── personal-info-step/
│   │   │   │   ├── loan-details-step/
│   │   │   │   ├── financial-info-step/
│   │   │   │   └── review-step/
│   │   │   ├── home-equity/
│   │   │   │   ├── personal-info-step/
│   │   │   │   ├── property-info-step/
│   │   │   │   ├── mortgage-info-step/
│   │   │   │   └── review-step/
│   │   │   ├── credit-card/
│   │   │   │   ├── personal-info-step/
│   │   │   │   ├── card-selection-step/
│   │   │   │   ├── financial-info-step/
│   │   │   │   └── review-step/
│   │   │   └── application-status/
│   │   │
│   │   ├── calculators/
│   │   │   ├── loan-calculator/
│   │   │   ├── mortgage-calculator/
│   │   │   ├── credit-card-payoff-calculator/
│   │   │   └── debt-to-income-calculator/
│   │   │
│   │   └── admin/
│   │       ├── application-review/
│   │       ├── user-management/
│   │       └── reports/
│   │
│   ├── shared/
│   │   ├── components/
│   │   │   ├── header/
│   │   │   ├── sidebar/
│   │   │   ├── footer/
│   │   │   ├── loader/
│   │   │   ├── toast/
│   │   │   ├── modal/
│   │   │   ├── stepper/
│   │   │   ├── file-upload/
│   │   │   ├── status-badge/
│   │   │   └── data-table/
│   │   ├── pipes/
│   │   │   ├── currency-format.pipe.ts
│   │   │   ├── date-format.pipe.ts
│   │   │   └── status-color.pipe.ts
│   │   └── validators/
│   │       ├── ssn.validator.ts
│   │       ├── vin.validator.ts
│   │       └── credit-score.validator.ts
│   │
│   ├── app.component.ts
│   ├── app.routes.ts
│   └── app.config.ts
│
├── assets/
│   ├── images/
│   ├── icons/
│   └── styles/
│
├── environments/
│   ├── environment.ts
│   └── environment.prod.ts
│
└── styles.scss
```

## 🚀 Getting Started

### Prerequisites
- Node.js 18+
- npm 9+
- Angular CLI 17+

### Installation

```bash
cd frontend/fintech-dashboard
npm install
```

### Development Server

```bash
npm start
# or
ng serve

# Navigate to http://localhost:4200
```

### Build

```bash
# Development build
npm run build

# Production build
npm run build:prod
# or
ng build --configuration production
```

## 🎨 UI Components

### Angular Material
All UI components use Angular Material for consistency:
- Forms: mat-form-field, mat-input, mat-select
- Navigation: mat-toolbar, mat-sidenav
- Buttons: mat-button, mat-raised-button
- Cards: mat-card
- Tables: mat-table
- Dialogs: mat-dialog
- Stepper: mat-stepper (for multi-step forms)

### Charts
Using ng2-charts (Chart.js wrapper):
- Line charts for transaction history
- Pie charts for spending categories
- Bar charts for monthly comparisons
- Doughnut charts for loan distribution

## 🔐 Authentication Flow

```typescript
// Login
authService.login(credentials) → Get JWT → Store token → Navigate to dashboard

// Protected routes
Route → Auth Guard → Check token → Allow/Deny

// API calls
HTTP Request → Auth Interceptor → Add JWT header → Send request
```

## 📱 Application Workflows

### Account Opening
1. Select account type
2. Enter personal information
3. Add joint applicant (optional)
4. Set initial deposit
5. Review and submit
6. Track application status

### Vehicle Loan
1. Enter personal information
2. Provide vehicle details (VIN, make, model)
3. Specify loan amount and term
4. Add co-applicant (optional)
5. Include trade-in (optional)
6. Calculate monthly payment
7. Review and submit

### Personal Loan
1. Enter personal information
2. Select loan purpose
3. Specify loan amount and term
4. Provide financial details
5. Pre-qualification check
6. Review and submit

### Credit Card
1. Compare card types
2. Select preferred card
3. Enter personal information
4. Provide financial details
5. Request credit limit
6. Instant decision (if qualified)
7. Review and submit

## 🎯 Key Components

### Multi-Step Forms
All application forms use Angular Material Stepper:

```typescript
<mat-stepper [linear]="true" #stepper>
  <mat-step [stepControl]="personalInfoForm">
    <ng-template matStepLabel>Personal Information</ng-template>
    <!-- Personal info form -->
  </mat-step>
  
  <mat-step [stepControl]="vehicleInfoForm">
    <ng-template matStepLabel>Vehicle Information</ng-template>
    <!-- Vehicle info form -->
  </mat-step>
  
  <mat-step>
    <ng-template matStepLabel>Review & Submit</ng-template>
    <!-- Review component -->
  </mat-step>
</mat-stepper>
```

### File Upload
Document upload component for applications:

```typescript
<app-file-upload
  [acceptedTypes]="['image/jpeg', 'image/png', 'application/pdf']"
  [maxSize]="10485760"
  (fileSelected)="onFileSelected($event)">
</app-file-upload>
```

### Calculators
Interactive financial calculators:

```typescript
<app-loan-calculator
  [loanAmount]="vehiclePrice"
  [downPayment]="downPayment"
  [termMonths]="termMonths"
  [interestRate]="interestRate"
  (paymentCalculated)="onPaymentCalculated($event)">
</app-loan-calculator>
```

## 🌐 API Integration

### Service Example

```typescript
@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private apiUrl = environment.apiUrl;
  
  submitVehicleLoanApplication(application: VehicleLoanApplication): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(
      `${this.apiUrl}/applications/vehicle-loan`,
      application
    );
  }
  
  getApplicationStatus(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(
      `${this.apiUrl}/applications/vehicle-loan/${id}`
    );
  }
}
```

## 📊 Dashboard Features

### User Dashboard
- Application status cards
- Recent transactions
- Pending actions
- Account balances
- Quick apply buttons
- Notifications

### Admin Dashboard
- All applications table
- Filter by status/type
- Application review interface
- Analytics and reports
- Bulk actions
- User management

## 🔔 Notifications

Real-time notifications for:
- Application status updates
- Transaction confirmations
- Account changes
- Payment reminders
- System alerts

## 🧪 Testing

```bash
# Unit tests
npm test
# or
ng test

# E2E tests
npm run e2e
# or
ng e2e
```

## 📦 Build & Deploy

```bash
# Build for production
npm run build:prod

# Output location
dist/fintech-dashboard/

# Deploy to server
# Upload dist/ folder to web server
```

## 🎨 Styling

### SCSS Structure
```
styles/
├── _variables.scss
├── _mixins.scss
├── _typography.scss
├── _colors.scss
├── _layout.scss
└── _components.scss
```

### Theme
Material Design theme with custom colors:
- Primary: #1976D2 (Blue)
- Accent: #FF4081 (Pink)
- Warn: #F44336 (Red)

## 🔒 Security

- XSS protection (Angular sanitization)
- CSRF tokens
- JWT authentication
- Role-based routing
- Input validation
- Secure HTTP (HTTPS in production)

## 📚 Additional Resources

- [Angular Documentation](https://angular.io/docs)
- [Angular Material](https://material.angular.io/)
- [RxJS](https://rxjs.dev/)
- [Chart.js](https://www.chartjs.org/)

## 🐛 Common Issues

### CORS Errors
Update proxy.conf.json:
```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false,
    "changeOrigin": true
  }
}
```

### Build Errors
Clear cache and reinstall:
```bash
rm -rf node_modules package-lock.json
npm install
```

## 🤝 Contributing

1. Create feature branch
2. Make changes
3. Test thoroughly
4. Submit pull request

---

**Built with Angular 17+ and Angular Material**
