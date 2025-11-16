import { createAction, props } from '@ngrx/store';
import { FormConfiguration } from '../../core/models/form-configuration.model';

// Load form configuration
export const loadFormConfig = createAction(
  '[Form Config] Load Form Config',
  props<{ formType: string }>()
);

export const loadFormConfigSuccess = createAction(
  '[Form Config] Load Form Config Success',
  props<{ formType: string; config: FormConfiguration }>()
);

export const loadFormConfigFailure = createAction(
  '[Form Config] Load Form Config Failure',
  props<{ formType: string; error: any }>()
);

// Load all form configurations
export const loadAllFormConfigs = createAction(
  '[Form Config] Load All Form Configs'
);

export const loadAllFormConfigsSuccess = createAction(
  '[Form Config] Load All Form Configs Success',
  props<{ configs: Record<string, FormConfiguration> }>()
);

export const loadAllFormConfigsFailure = createAction(
  '[Form Config] Load All Form Configs Failure',
  props<{ error: any }>()
);

// Clear form config
export const clearFormConfig = createAction(
  '[Form Config] Clear Form Config',
  props<{ formType: string }>()
);
