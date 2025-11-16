import { createFeatureSelector, createSelector } from '@ngrx/store';
import { ApplicationState, selectAll, selectEntities } from './application.reducer';

export const selectApplicationState = createFeatureSelector<ApplicationState>('application');

export const selectAllApplications = createSelector(
  selectApplicationState,
  selectAll
);

export const selectApplicationEntities = createSelector(
  selectApplicationState,
  selectEntities
);

export const selectApplicationById = (id: number) => createSelector(
  selectApplicationEntities,
  (entities) => entities[id]
);

export const selectApplicationLoading = createSelector(
  selectApplicationState,
  (state) => state.loading
);

export const selectApplicationError = createSelector(
  selectApplicationState,
  (state) => state.error
);

export const selectCurrentFormData = createSelector(
  selectApplicationState,
  (state) => state.currentFormData
);

export const selectTotalApplications = createSelector(
  selectApplicationState,
  (state) => state.totalElements
);
