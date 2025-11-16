# Formly + NgRx Dynamic Forms Integration Guide

## Overview

This project has been enhanced with **Formly Framework** for dynamic UI generation and **NgRx** for centralized state management. All application forms are now driven by JSON configurations served from the backend, eliminating the need for hardcoded form templates.

## Architecture

### Backend (Spring Boot)
- **Form Configuration Service**: Loads and serves Formly JSON configurations
- **REST API Endpoints**:
  - `GET /api/forms/{formType}` - Get specific form configuration
  - `GET /api/forms` - Get all form configurations
  - `POST /api/forms/reload` - Reload all configurations
  - `POST /api/forms/reload/{formType}` - Reload specific configuration

### Frontend (Angular 17)

#### NgRx Store Structure
```
store/
├── form-config/              # Form configuration state
│   ├── form-config.actions.ts
│   ├── form-config.reducer.ts
│   ├── form-config.effects.ts
│   └── form-config.selectors.ts
└── applications/             # Application submission state
    ├── application.actions.ts
    ├── application.reducer.ts
    ├── application.effects.ts
    └── application.selectors.ts
```

#### Dynamic Form Component
Location: `src/app/shared/components/dynamic-form/`

A reusable standalone component that renders any form type dynamically:
```typescript
<app-dynamic-form
  formType="account-opening"
  [initialModel]="initialModel"
  submitButtonText="Submit Application"
  (formSubmit)="onFormSubmit($event)"
  (formCancel)="onFormCancel()">
</app-dynamic-form>
```

## Dependencies

### Formly
```json
"@ngx-formly/core": "^6.2.3",
"@ngx-formly/material": "^6.2.3"
```

### NgRx
```json
"@ngrx/store": "^17.0.0",
"@ngrx/effects": "^17.0.0",
"@ngrx/entity": "^17.0.0",
"@ngrx/store-devtools": "^17.0.0"
```

## Form Configuration Format

### Example: Account Opening Form
Location: `backend/application-service/src/main/resources/forms/account-opening-form.json`

```json
{
  "formType": "account-opening",
  "version": "1.0",
  "fields": [
    {
      "fieldGroupClassName": "stepper",
      "fieldGroup": [
        {
          "props": { "label": "Personal Information" },
          "fieldGroup": [
            {
              "key": "applicantName",
              "type": "input",
              "props": {
                "label": "Full Name",
                "placeholder": "Enter your full name",
                "required": true
              }
            }
          ]
        }
      ]
    }
  ],
  "model": {},
  "options": {}
}
```

### Supported Field Types
- **input**: Text input fields
- **textarea**: Multi-line text input
- **select**: Dropdown selection
- **radio**: Radio button groups
- **checkbox**: Checkbox fields
- **datepicker**: Date selection
- **stepper**: Multi-step forms

### Validation Rules
- **required**: Field is required
- **email**: Email format validation
- **pattern**: Regex pattern matching
- **min/max**: Numeric range validation
- **minLength/maxLength**: String length validation

## Usage Guide

### 1. Create a Form JSON Configuration

Add a new JSON file in `backend/application-service/src/main/resources/forms/`:

```json
{
  "formType": "new-application-type",
  "version": "1.0",
  "fields": [
    // Your Formly field configurations
  ],
  "model": {
    // Default values
  },
  "options": {}
}
```

### 2. Use the Dynamic Form Component

Create a new component that uses the dynamic form:

```typescript
import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { Store } from '@ngrx/store';
import { DynamicFormComponent } from '../../../shared/components/dynamic-form/dynamic-form.component';
import * as ApplicationActions from '../../../store/applications/application.actions';

@Component({
  selector: 'app-my-application',
  standalone: true,
  imports: [DynamicFormComponent],
  template: `
    <app-dynamic-form
      formType="new-application-type"
      [initialModel]="{}"
      (formSubmit)="onFormSubmit($event)"
      (formCancel)="onFormCancel()">
    </app-dynamic-form>
  `
})
export class MyApplicationComponent {
  constructor(private store: Store, private router: Router) {}
  
  onFormSubmit(formData: any): void {
    this.store.dispatch(
      ApplicationActions.submitApplication({
        applicationType: 'new-application-type',
        data: formData
      })
    );
    this.router.navigate(['/applications']);
  }
  
  onFormCancel(): void {
    this.router.navigate(['/dashboard']);
  }
}
```

### 3. No Frontend Code Changes Required

Once the dynamic form component is set up, adding new form types only requires:
1. Create a new JSON file in the backend
2. Restart the backend service
3. Use the dynamic form component with the new `formType`

## Benefits

### ✅ Scalability
- Add new form types without frontend code changes
- Forms defined in JSON, not TypeScript/HTML

### ✅ Maintainability
- Single source of truth for form structure
- Easier to update form fields and validations
- Consistent form behavior across the application

### ✅ Flexibility
- Business users can modify forms by editing JSON
- A/B testing different form layouts
- Quick iterations without frontend deployments

### ✅ Type Safety
- NgRx provides typed state management
- TypeScript interfaces for all data structures

### ✅ Developer Experience
- NgRx DevTools for debugging state changes
- Hot reload form configurations without rebuild
- Reusable dynamic form component

## State Management Flow

### Form Configuration Loading
```
1. Component dispatches loadFormConfig action
2. Effect calls backend API via FormConfigService
3. Backend returns Formly JSON configuration
4. Reducer updates state with configuration
5. Component selector provides data to template
6. Formly renders form from configuration
```

### Application Submission
```
1. User fills out and submits form
2. Component emits formSubmit event with data
3. Parent component dispatches submitApplication action
4. Effect calls backend API with application data
5. Backend processes and stores application
6. Reducer updates state with submission result
7. Component navigates to applications list
```

## Available Form Types

1. **account-opening** - Bank account applications (4-step stepper)
2. **credit-card** - Credit card applications (5-step stepper)
3. **vehicle-loan** - Vehicle loan applications (3-step stepper)
4. **personal-loan** - Personal loan applications (3-step stepper)
5. **home-equity** - Home equity line of credit (3-step stepper)

## NgRx DevTools

Access Redux DevTools in Chrome/Firefox to:
- Inspect current state
- Time-travel debugging
- Action replay
- State diffing

Install browser extension: [Redux DevTools](https://github.com/reduxjs/redux-devtools)

## Testing

### Testing Form Configurations
```bash
# Get all form configurations
curl http://localhost:8086/api/forms

# Get specific form configuration
curl http://localhost:8086/api/forms/account-opening

# Reload configurations
curl -X POST http://localhost:8086/api/forms/reload
```

### Testing Frontend
```bash
# Start development server
cd frontend/fintech-dashboard
npm start

# Navigate to form
http://localhost:4200/applications/account-opening
```

## Migration Guide

To migrate existing forms to use dynamic forms:

1. **Create JSON configuration** for the form
2. **Replace component** implementation with dynamic form usage
3. **Remove old templates** (.html files)
4. **Remove unused imports** (Material form modules, ReactiveFormsModule validators)
5. **Test form** loading, validation, and submission

### Before (Static Form)
```typescript
// 200+ lines of FormBuilder code, validators, template
personalInfoForm = this.fb.group({
  applicantName: ['', [Validators.required]],
  email: ['', [Validators.required, Validators.email]],
  // ... 50+ more fields
});
```

### After (Dynamic Form)
```typescript
// 20 lines of clean code
<app-dynamic-form
  formType="account-opening"
  (formSubmit)="onFormSubmit($event)">
</app-dynamic-form>
```

## Troubleshooting

### Form Not Loading
- Check backend service is running: `http://localhost:8086/api/forms`
- Verify JSON file exists in `src/main/resources/forms/`
- Check browser console for errors
- Verify formType matches JSON filename (without .json extension)

### Validation Not Working
- Check field `props.required` is set in JSON
- Verify validation messages in `app.config.ts`
- Check browser console for Formly errors

### NgRx State Issues
- Open Redux DevTools
- Check action history
- Verify effects are registered in `app.config.ts`
- Check selectors are returning expected data

## Best Practices

1. **Form Field Keys**: Use camelCase for consistency
2. **Validation**: Define validation rules in JSON, not component
3. **Model Transformation**: Transform form data in component before submission
4. **Error Handling**: Use NgRx effects for API error handling
5. **Loading States**: Show spinners during form config loading
6. **Form Reset**: Clear form data on navigation or cancellation

## Resources

- [Formly Documentation](https://formly.dev/)
- [NgRx Documentation](https://ngrx.io/)
- [Angular Material](https://material.angular.io/)
- [RxJS Documentation](https://rxjs.dev/)

## Next Steps

1. Migrate remaining form components (credit-card, vehicle-loan, etc.)
2. Add custom Formly field types for specialized inputs
3. Implement form versioning for backward compatibility
4. Add form analytics and tracking
5. Create form builder UI for business users
