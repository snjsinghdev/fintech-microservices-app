import { createReducer, on } from '@ngrx/store';
import { EntityState, EntityAdapter, createEntityAdapter } from '@ngrx/entity';
import { ApplicationListItem, ApplicationResponse } from '../../core/models/application.model';
import * as ApplicationActions from './application.actions';

// Use a union type that can handle both full and list items
export type ApplicationEntity = ApplicationResponse | ApplicationListItem;

export interface ApplicationState extends EntityState<ApplicationEntity> {
  loading: boolean;
  error: any;
  currentFormData: { formType: string; data: any } | null;
  totalElements: number;
}

export const adapter: EntityAdapter<ApplicationEntity> = createEntityAdapter<ApplicationEntity>({
  selectId: (app: ApplicationEntity) => app.id
});

export const initialState: ApplicationState = adapter.getInitialState({
  loading: false,
  error: null,
  currentFormData: null,
  totalElements: 0
});

export const applicationReducer = createReducer(
  initialState,
  
  // Submit application
  on(ApplicationActions.submitApplication, (state) => ({
    ...state,
    loading: true,
    error: null
  })),
  
  on(ApplicationActions.submitApplicationSuccess, (state, { application }) =>
    adapter.addOne(application, {
      ...state,
      loading: false,
      currentFormData: null
    })
  ),
  
  on(ApplicationActions.submitApplicationFailure, (state, { error }) => ({
    ...state,
    loading: false,
    error
  })),
  
  // Load user applications
  on(ApplicationActions.loadUserApplications, (state) => ({
    ...state,
    loading: true,
    error: null
  })),
  
  on(ApplicationActions.loadUserApplicationsSuccess, (state, { applications, totalElements }) =>
    adapter.setAll(applications, {
      ...state,
      loading: false,
      totalElements
    })
  ),
  
  on(ApplicationActions.loadUserApplicationsFailure, (state, { error }) => ({
    ...state,
    loading: false,
    error
  })),
  
  // Load single application
  on(ApplicationActions.loadApplication, (state) => ({
    ...state,
    loading: true,
    error: null
  })),
  
  on(ApplicationActions.loadApplicationSuccess, (state, { application }) =>
    adapter.upsertOne(application, {
      ...state,
      loading: false
    })
  ),
  
  on(ApplicationActions.loadApplicationFailure, (state, { error }) => ({
    ...state,
    loading: false,
    error
  })),
  
  // Clear applications
  on(ApplicationActions.clearApplications, (state) =>
    adapter.removeAll({
      ...state,
      totalElements: 0
    })
  ),
  
  // Current form data
  on(ApplicationActions.setCurrentFormData, (state, { formType, data }) => ({
    ...state,
    currentFormData: { formType, data }
  })),
  
  on(ApplicationActions.clearCurrentFormData, (state) => ({
    ...state,
    currentFormData: null
  }))
);

export const { selectAll, selectEntities, selectIds, selectTotal } = adapter.getSelectors();
