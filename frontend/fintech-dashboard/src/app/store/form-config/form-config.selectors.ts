import { createFeatureSelector, createSelector } from '@ngrx/store';
import { FormConfigState, selectAll, selectEntities } from './form-config.reducer';

export const selectFormConfigState = createFeatureSelector<FormConfigState>('formConfig');

export const selectAllFormConfigs = createSelector(
  selectFormConfigState,
  selectAll
);

export const selectFormConfigEntities = createSelector(
  selectFormConfigState,
  selectEntities
);

export const selectFormConfigByType = (formType: string) => createSelector(
  selectFormConfigEntities,
  (entities) => entities[formType]
);

export const selectFormConfigLoading = createSelector(
  selectFormConfigState,
  (state) => state.loading
);

export const selectFormConfigError = createSelector(
  selectFormConfigState,
  (state) => state.error
);
