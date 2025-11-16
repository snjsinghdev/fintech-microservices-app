import { Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { of } from 'rxjs';
import { map, catchError, switchMap } from 'rxjs/operators';
import { FormConfigService } from '../../core/services/form-config.service';
import * as FormConfigActions from './form-config.actions';

@Injectable()
export class FormConfigEffects {
  
  loadFormConfig$ = createEffect(() =>
    this.actions$.pipe(
      ofType(FormConfigActions.loadFormConfig),
      switchMap(({ formType }) =>
        this.formConfigService.getFormConfiguration(formType).pipe(
          map(config => FormConfigActions.loadFormConfigSuccess({ formType, config })),
          catchError(error => of(FormConfigActions.loadFormConfigFailure({ formType, error })))
        )
      )
    )
  );
  
  loadAllFormConfigs$ = createEffect(() =>
    this.actions$.pipe(
      ofType(FormConfigActions.loadAllFormConfigs),
      switchMap(() =>
        this.formConfigService.getAllFormConfigurations().pipe(
          map(configs => FormConfigActions.loadAllFormConfigsSuccess({ configs })),
          catchError(error => of(FormConfigActions.loadAllFormConfigsFailure({ error })))
        )
      )
    )
  );
  
  constructor(
    private actions$: Actions,
    private formConfigService: FormConfigService
  ) {}
}
