import { createReducer, on } from '@ngrx/store';
import { EntityState, EntityAdapter, createEntityAdapter } from '@ngrx/entity';
import { FormConfiguration } from '../../core/models/form-configuration.model';
import * as FormConfigActions from './form-config.actions';

export interface FormConfigState extends EntityState<FormConfiguration> {
  loading: boolean;
  error: any;
}

export const adapter: EntityAdapter<FormConfiguration> = createEntityAdapter<FormConfiguration>({
  selectId: (config: FormConfiguration) => config.formType
});

export const initialState: FormConfigState = adapter.getInitialState({
  loading: false,
  error: null
});

export const formConfigReducer = createReducer(
  initialState,
  
  // Load single form config
  on(FormConfigActions.loadFormConfig, (state) => ({
    ...state,
    loading: true,
    error: null
  })),
  
  on(FormConfigActions.loadFormConfigSuccess, (state, { formType, config }) =>
    adapter.upsertOne(config, {
      ...state,
      loading: false
    })
  ),
  
  on(FormConfigActions.loadFormConfigFailure, (state, { error }) => ({
    ...state,
    loading: false,
    error
  })),
  
  // Load all form configs
  on(FormConfigActions.loadAllFormConfigs, (state) => ({
    ...state,
    loading: true,
    error: null
  })),
  
  on(FormConfigActions.loadAllFormConfigsSuccess, (state, { configs }) =>
    adapter.setAll(Object.values(configs), {
      ...state,
      loading: false
    })
  ),
  
  on(FormConfigActions.loadAllFormConfigsFailure, (state, { error }) => ({
    ...state,
    loading: false,
    error
  })),
  
  // Clear form config
  on(FormConfigActions.clearFormConfig, (state, { formType }) =>
    adapter.removeOne(formType, state)
  )
);

export const { selectAll, selectEntities, selectIds, selectTotal } = adapter.getSelectors();
