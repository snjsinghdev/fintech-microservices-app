import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { ReactiveFormsModule, FormGroup } from '@angular/forms';
import { FormlyModule, FormlyFieldConfig } from '@ngx-formly/core';
import { FormlyMaterialModule } from '@ngx-formly/material';
import { Subject, takeUntil } from 'rxjs';
import { MultiPageFormService, FormDefinition, FormPage, FormProgress } from '../../../core/services/multi-page-form.service';

@Component({
  selector: 'app-multi-page-form-container',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    FormlyModule,
    FormlyMaterialModule
  ],
  template: `
    <div class="multi-page-form-container">
      <!-- Progress Bar -->
      <div class="progress-section" *ngIf="formDefinition">
        <div class="progress-header">
          <h2>{{ formDefinition.formName }}</h2>
          <span class="progress-text">
            Step {{ currentPageIndex + 1 }} of {{ totalPages }}
          </span>
        </div>
        
        <!-- Progress Steps -->
        <div class="progress-steps">
          <div 
            *ngFor="let page of formDefinition.pages; let i = index" 
            class="progress-step"
            [class.active]="i === currentPageIndex"
            [class.completed]="isPageCompleted(i)"
            (click)="goToPage(i)">
            <div class="step-circle">
              <span *ngIf="!isPageCompleted(i)">{{ i + 1 }}</span>
              <span *ngIf="isPageCompleted(i)" class="check-icon">✓</span>
            </div>
            <div class="step-label">{{ page.pageTitle }}</div>
          </div>
        </div>
        
        <!-- Progress Bar -->
        <div class="progress-bar-container">
          <div class="progress-bar">
            <div 
              class="progress-bar-fill" 
              [style.width.%]="progressPercentage">
            </div>
          </div>
          <span class="progress-percentage">{{ progressPercentage }}% Complete</span>
        </div>
      </div>

      <!-- Current Page Content -->
      <div class="page-content" *ngIf="currentPage && fields">
        <div class="page-header">
          <h3>{{ currentPage.pageTitle }}</h3>
          <p *ngIf="currentPage.pageSubtitle" class="page-subtitle">
            {{ currentPage.pageSubtitle }}
          </p>
        </div>

        <!-- Formly Form -->
        <form [formGroup]="form" (ngSubmit)="onSubmit()" class="formly-form">
          <formly-form 
            [form]="form" 
            [fields]="fields" 
            [model]="model">
          </formly-form>

          <!-- Navigation Buttons -->
          <div class="form-actions">
            <button 
              type="button" 
              class="btn btn-secondary"
              *ngIf="canGoPrevious"
              (click)="onPrevious()">
              ← Previous
            </button>
            
            <button 
              type="button" 
              class="btn btn-outline-secondary"
              (click)="onSaveProgress()">
              Save Progress
            </button>
            
            <button 
              type="submit" 
              class="btn btn-primary"
              [disabled]="!form.valid">
              <span *ngIf="canGoNext">Next →</span>
              <span *ngIf="!canGoNext">Submit Application</span>
            </button>
          </div>
        </form>
      </div>

      <!-- Loading State -->
      <div class="loading-container" *ngIf="loading">
        <div class="spinner"></div>
        <p>Loading form...</p>
      </div>

      <!-- Error State -->
      <div class="error-container" *ngIf="error">
        <div class="error-message">
          <h3>Error Loading Form</h3>
          <p>{{ error }}</p>
          <button class="btn btn-primary" (click)="retry()">Retry</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .multi-page-form-container {
      max-width: 900px;
      margin: 0 auto;
      padding: 2rem;
    }

    .progress-section {
      background: white;
      border-radius: 12px;
      padding: 2rem;
      margin-bottom: 2rem;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .progress-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
    }

    .progress-header h2 {
      margin: 0;
      color: #1a1a1a;
      font-size: 1.75rem;
    }

    .progress-text {
      color: #666;
      font-weight: 500;
    }

    .progress-steps {
      display: flex;
      justify-content: space-between;
      margin-bottom: 1.5rem;
      position: relative;
    }

    .progress-step {
      display: flex;
      flex-direction: column;
      align-items: center;
      flex: 1;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .step-circle {
      width: 50px;
      height: 50px;
      border-radius: 50%;
      background: #e0e0e0;
      color: #666;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 1.25rem;
      margin-bottom: 0.5rem;
      transition: all 0.3s ease;
      z-index: 1;
    }

    .progress-step.active .step-circle {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      transform: scale(1.1);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
    }

    .progress-step.completed .step-circle {
      background: #48bb78;
      color: white;
    }

    .check-icon {
      font-size: 1.5rem;
    }

    .step-label {
      font-size: 0.875rem;
      color: #666;
      text-align: center;
      max-width: 120px;
    }

    .progress-step.active .step-label {
      color: #667eea;
      font-weight: 600;
    }

    .progress-bar-container {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .progress-bar {
      flex: 1;
      height: 8px;
      background: #e0e0e0;
      border-radius: 4px;
      overflow: hidden;
    }

    .progress-bar-fill {
      height: 100%;
      background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
      transition: width 0.5s ease;
    }

    .progress-percentage {
      font-weight: 600;
      color: #667eea;
      min-width: 100px;
      text-align: right;
    }

    .page-content {
      background: white;
      border-radius: 12px;
      padding: 2rem;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .page-header {
      margin-bottom: 2rem;
      padding-bottom: 1rem;
      border-bottom: 2px solid #f0f0f0;
    }

    .page-header h3 {
      margin: 0 0 0.5rem 0;
      color: #1a1a1a;
      font-size: 1.5rem;
    }

    .page-subtitle {
      color: #666;
      margin: 0;
    }

    .formly-form {
      margin-bottom: 2rem;
    }

    .form-actions {
      display: flex;
      justify-content: space-between;
      gap: 1rem;
      padding-top: 2rem;
      border-top: 2px solid #f0f0f0;
    }

    .btn {
      padding: 0.75rem 2rem;
      border: none;
      border-radius: 8px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.3s ease;
      font-size: 1rem;
    }

    .btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }

    .btn-primary:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
    }

    .btn-primary:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    .btn-secondary {
      background: #6c757d;
      color: white;
    }

    .btn-secondary:hover {
      background: #5a6268;
    }

    .btn-outline-secondary {
      background: transparent;
      border: 2px solid #6c757d;
      color: #6c757d;
    }

    .btn-outline-secondary:hover {
      background: #6c757d;
      color: white;
    }

    .loading-container, .error-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 4rem 2rem;
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .spinner {
      border: 4px solid #f3f3f3;
      border-top: 4px solid #667eea;
      border-radius: 50%;
      width: 50px;
      height: 50px;
      animation: spin 1s linear infinite;
      margin-bottom: 1rem;
    }

    @keyframes spin {
      0% { transform: rotate(0deg); }
      100% { transform: rotate(360deg); }
    }

    .error-message {
      text-align: center;
    }

    .error-message h3 {
      color: #e53e3e;
      margin-bottom: 1rem;
    }

    @media (max-width: 768px) {
      .multi-page-form-container {
        padding: 1rem;
      }

      .progress-steps {
        flex-wrap: wrap;
        gap: 1rem;
      }

      .progress-step {
        min-width: 80px;
      }

      .form-actions {
        flex-direction: column;
      }

      .btn {
        width: 100%;
      }
    }
  `]
})
export class MultiPageFormContainerComponent implements OnInit, OnDestroy {
  formDefinition: FormDefinition | null = null;
  currentPage: FormPage | null = null;
  currentPageIndex: number = 0;
  totalPages: number = 0;
  progressPercentage: number = 0;
  
  form = new FormGroup({});
  model: any = {};
  fields: FormlyFieldConfig[] = [];
  
  loading: boolean = true;
  error: string | null = null;
  
  canGoNext: boolean = true;
  canGoPrevious: boolean = false;
  
  private destroy$ = new Subject<void>();
  private formType: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private multiPageFormService: MultiPageFormService
  ) {}

  ngOnInit(): void {
    // Get form type from route parameter
    this.formType = this.route.snapshot.data['formType'];
    
    if (!this.formType) {
      this.error = 'Form type not specified';
      this.loading = false;
      return;
    }

    this.loadFormDefinition();
    this.subscribeToProgress();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    this.multiPageFormService.resetProgress();
  }

  private loadFormDefinition(): void {
    this.loading = true;
    this.multiPageFormService.getFormDefinition(this.formType)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (definition) => {
          this.formDefinition = definition;
          this.totalPages = definition.pages?.length || 0;
          if (this.totalPages > 0) {
            this.loadPage(0);
          }
          this.loading = false;
        },
        error: (err) => {
          this.error = err.message || 'Failed to load form';
          this.loading = false;
        }
      });
  }

  private subscribeToProgress(): void {
    this.multiPageFormService.getProgress()
      .pipe(takeUntil(this.destroy$))
      .subscribe((progress: FormProgress | null) => {
        if (progress) {
          this.currentPageIndex = progress.currentPageIndex;
          this.canGoNext = progress.canGoNext;
          this.canGoPrevious = progress.canGoPrevious;
          this.progressPercentage = this.multiPageFormService.getProgressPercentage();
        }
      });
  }

  private loadPage(pageIndex: number): void {
    if (!this.formDefinition || !this.formDefinition.pages) return;
    
    this.currentPage = this.formDefinition.pages[pageIndex];
    this.model = this.multiPageFormService.getFormData();
    this.fields = this.convertFieldsToFormly(this.currentPage.fields);
    this.multiPageFormService.setCurrentPage(pageIndex);
  }

  private convertFieldsToFormly(fields: any[]): FormlyFieldConfig[] {
    return fields.map(field => ({
      key: field.fieldKey,
      type: field.fieldType,
      templateOptions: {
        label: field.label,
        placeholder: field.placeholder,
        required: field.required,
        readonly: field.readonly,
        options: field.fieldOptions,
        ...field.props
      },
      validators: field.validationRules,
      className: field.props?.className || ''
    }));
  }

  onSubmit(): void {
    if (this.form.valid) {
      // Mark current page as completed
      this.multiPageFormService.markPageCompleted(this.currentPageIndex, this.model);
      
      if (this.canGoNext) {
        // Navigate to next page
        this.multiPageFormService.goToNextPage();
        this.loadPage(this.currentPageIndex + 1);
        window.scrollTo(0, 0);
      } else {
        // Submit the complete form
        this.submitApplication();
      }
    }
  }

  onPrevious(): void {
    if (this.multiPageFormService.goToPreviousPage()) {
      this.loadPage(this.currentPageIndex - 1);
      window.scrollTo(0, 0);
    }
  }

  onSaveProgress(): void {
    this.multiPageFormService.markPageCompleted(this.currentPageIndex, this.model);
    alert('Progress saved! You can continue later.');
  }

  goToPage(pageIndex: number): void {
    // Only allow navigation to completed pages or next immediate page
    if (this.isPageCompleted(pageIndex) || pageIndex === this.currentPageIndex + 1) {
      this.loadPage(pageIndex);
      window.scrollTo(0, 0);
    }
  }

  isPageCompleted(pageIndex: number): boolean {
    const progress = this.multiPageFormService.getProgress();
    return false; // Simplified - implement based on your requirements
  }

  private submitApplication(): void {
    const formData = this.multiPageFormService.getFormData();
    console.log('Submitting application:', formData);
    
    // TODO: Submit to backend application-service
    // this.applicationService.submitApplication(this.formType, formData).subscribe(...)
    
    alert('Application submitted successfully!');
    this.router.navigate(['/applications']);
  }

  retry(): void {
    this.error = null;
    this.loadFormDefinition();
  }
}
