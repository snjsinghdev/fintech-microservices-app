import { Component, Input, Output, EventEmitter, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormGroup } from '@angular/forms';
import { FormlyModule, FormlyFieldConfig } from '@ngx-formly/core';
import { FormlyMaterialModule } from '@ngx-formly/material';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { Store } from '@ngrx/store';
import { Subject, takeUntil } from 'rxjs';
import { FormConfiguration } from '../../../core/models/form-configuration.model';
import * as FormConfigActions from '../../../store/form-config/form-config.actions';
import { selectFormConfigByType, selectFormConfigLoading } from '../../../store/form-config/form-config.selectors';

@Component({
  selector: 'app-dynamic-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FormlyModule,
    FormlyMaterialModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatIconModule
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrls: ['./dynamic-form.component.scss']
})
export class DynamicFormComponent implements OnInit, OnDestroy {
  @Input() formType!: string;
  @Input() initialModel: any = {};
  @Input() submitButtonText = 'Submit';
  @Output() formSubmit = new EventEmitter<any>();
  @Output() formCancel = new EventEmitter<void>();
  
  form = new FormGroup({});
  model: any = {};
  fields: FormlyFieldConfig[] = [];
  options: any = {};
  
  loading = false;
  submitting = false;
  error: string | null = null;
  
  private destroy$ = new Subject<void>();
  
  constructor(private store: Store) {}
  
  ngOnInit() {
    this.model = { ...this.initialModel };
    this.loadFormConfiguration();
    
    // Subscribe to loading state
    this.store.select(selectFormConfigLoading)
      .pipe(takeUntil(this.destroy$))
      .subscribe(loading => this.loading = loading);
    
    // Subscribe to form configuration
    this.store.select(selectFormConfigByType(this.formType))
      .pipe(takeUntil(this.destroy$))
      .subscribe(config => {
        if (config) {
          this.setupForm(config);
        }
      });
  }
  
  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }
  
  private loadFormConfiguration() {
    this.store.dispatch(FormConfigActions.loadFormConfig({ formType: this.formType }));
  }
  
  private setupForm(config: FormConfiguration) {
    this.fields = config.fields || [];
    this.model = { ...config.model, ...this.initialModel };
    this.options = config.options || {};
    this.error = null;
  }
  
  onSubmit() {
    if (this.form.valid) {
      this.submitting = true;
      this.formSubmit.emit(this.model);
    }
  }
  
  onCancel() {
    this.formCancel.emit();
  }
  
  resetForm() {
    this.form.reset();
    this.model = { ...this.initialModel };
    this.submitting = false;
  }
}
