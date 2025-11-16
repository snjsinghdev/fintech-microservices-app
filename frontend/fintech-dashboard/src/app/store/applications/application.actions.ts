import { createAction, props } from '@ngrx/store';
import { ApplicationListItem, ApplicationResponse } from '../../core/models/application.model';

export interface ApplicationRequest {
  [key: string]: any;
}

// Submit application
export const submitApplication = createAction(
  '[Application] Submit Application',
  props<{ applicationType: string; data: ApplicationRequest }>()
);

export const submitApplicationSuccess = createAction(
  '[Application] Submit Application Success',
  props<{ application: ApplicationResponse }>()
);

export const submitApplicationFailure = createAction(
  '[Application] Submit Application Failure',
  props<{ error: any }>()
);

// Load user applications
export const loadUserApplications = createAction(
  '[Application] Load User Applications',
  props<{ page?: number; size?: number }>()
);

export const loadUserApplicationsSuccess = createAction(
  '[Application] Load User Applications Success',
  props<{ applications: ApplicationListItem[]; totalElements: number }>()
);

export const loadUserApplicationsFailure = createAction(
  '[Application] Load User Applications Failure',
  props<{ error: any }>()
);

// Load single application
export const loadApplication = createAction(
  '[Application] Load Application',
  props<{ id: number; applicationType: string }>()
);

export const loadApplicationSuccess = createAction(
  '[Application] Load Application Success',
  props<{ application: ApplicationResponse }>()
);

export const loadApplicationFailure = createAction(
  '[Application] Load Application Failure',
  props<{ error: any }>()
);

// Clear applications
export const clearApplications = createAction(
  '[Application] Clear Applications'
);

// Set current form data (for multi-step forms)
export const setCurrentFormData = createAction(
  '[Application] Set Current Form Data',
  props<{ formType: string; data: any }>()
);

export const clearCurrentFormData = createAction(
  '[Application] Clear Current Form Data'
);
