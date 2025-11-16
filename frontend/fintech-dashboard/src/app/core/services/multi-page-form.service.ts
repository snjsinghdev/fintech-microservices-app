import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { map, tap } from 'rxjs/operators';

export interface FormPage {
  id: number;
  pageKey: string;
  pageTitle: string;
  pageSubtitle?: string;
  sequenceOrder: number;
  isOptional: boolean;
  icon?: string;
  fields: FormField[];
}

export interface FormField {
  id: number;
  fieldKey: string;
  fieldType: string;
  label: string;
  placeholder?: string;
  required: boolean;
  readonly: boolean;
  sequenceOrder: number;
  validationRules?: any;
  fieldOptions?: any[];
  props?: any;
}

export interface FormDefinition {
  id: number;
  formType: string;
  formName: string;
  description?: string;
  isMultiPage: boolean;
  status: string;
  version: number;
  pages: FormPage[];
  routes?: FormRoute[];
}

export interface FormRoute {
  id: number;
  fromPageId?: number;
  toPageId: number;
  routeType: 'NEXT' | 'PREVIOUS' | 'CONDITIONAL' | 'SKIP';
  priority: number;
  isDefault: boolean;
}

export interface FormProgress {
  currentPageIndex: number;
  totalPages: number;
  completedPages: number[];
  formData: any;
  canGoNext: boolean;
  canGoPrevious: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class MultiPageFormService {
  private apiUrl = 'http://localhost:8087/api/forms';
  private formProgress$ = new BehaviorSubject<FormProgress | null>(null);
  private formData: any = {};

  constructor(private http: HttpClient) {}

  /**
   * Get form definition from form-config-service
   */
  getFormDefinition(formType: string): Observable<FormDefinition> {
    return this.http.get<FormDefinition>(`${this.apiUrl}/${formType}/runtime`).pipe(
      map(response => {
        // Initialize form progress
        const totalPages = response.pages?.length || 0;
        this.initializeProgress(totalPages);
        return response;
      })
    );
  }

  /**
   * Get specific page from form
   */
  getFormPage(formType: string, pageKey: string): Observable<FormPage> {
    return this.http.get<FormPage>(`${this.apiUrl}/${formType}/pages/${pageKey}`);
  }

  /**
   * Initialize form progress tracking
   */
  private initializeProgress(totalPages: number): void {
    this.formProgress$.next({
      currentPageIndex: 0,
      totalPages,
      completedPages: [],
      formData: {},
      canGoNext: true,
      canGoPrevious: false
    });
  }

  /**
   * Get current form progress
   */
  getProgress(): Observable<FormProgress | null> {
    return this.formProgress$.asObservable();
  }

  /**
   * Update current page
   */
  setCurrentPage(pageIndex: number): void {
    const progress = this.formProgress$.value;
    if (progress) {
      this.formProgress$.next({
        ...progress,
        currentPageIndex: pageIndex,
        canGoNext: pageIndex < progress.totalPages - 1,
        canGoPrevious: pageIndex > 0
      });
    }
  }

  /**
   * Mark page as completed
   */
  markPageCompleted(pageIndex: number, pageData: any): void {
    const progress = this.formProgress$.value;
    if (progress) {
      const completedPages = [...progress.completedPages];
      if (!completedPages.includes(pageIndex)) {
        completedPages.push(pageIndex);
      }
      
      // Merge page data into form data
      this.formData = { ...this.formData, ...pageData };
      
      this.formProgress$.next({
        ...progress,
        completedPages,
        formData: this.formData
      });
    }
  }

  /**
   * Navigate to next page
   */
  goToNextPage(): boolean {
    const progress = this.formProgress$.value;
    if (progress && progress.canGoNext) {
      this.setCurrentPage(progress.currentPageIndex + 1);
      return true;
    }
    return false;
  }

  /**
   * Navigate to previous page
   */
  goToPreviousPage(): boolean {
    const progress = this.formProgress$.value;
    if (progress && progress.canGoPrevious) {
      this.setCurrentPage(progress.currentPageIndex - 1);
      return true;
    }
    return false;
  }

  /**
   * Get all collected form data
   */
  getFormData(): any {
    return { ...this.formData };
  }

  /**
   * Set form data (for restoring saved progress)
   */
  setFormData(data: any): void {
    this.formData = { ...data };
    const progress = this.formProgress$.value;
    if (progress) {
      this.formProgress$.next({
        ...progress,
        formData: this.formData
      });
    }
  }

  /**
   * Reset form progress
   */
  resetProgress(): void {
    this.formData = {};
    this.formProgress$.next(null);
  }

  /**
   * Calculate progress percentage
   */
  getProgressPercentage(): number {
    const progress = this.formProgress$.value;
    if (!progress || progress.totalPages === 0) return 0;
    return Math.round((progress.completedPages.length / progress.totalPages) * 100);
  }

  /**
   * Check if form is complete
   */
  isFormComplete(): boolean {
    const progress = this.formProgress$.value;
    if (!progress) return false;
    return progress.completedPages.length === progress.totalPages;
  }
}
