import { Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { of } from 'rxjs';
import { map, catchError, switchMap } from 'rxjs/operators';
import { ApplicationService } from '../../core/services/application.service';
import * as ApplicationActions from './application.actions';

@Injectable()
export class ApplicationEffects {
  
  submitApplication$ = createEffect(() =>
    this.actions$.pipe(
      ofType(ApplicationActions.submitApplication),
      switchMap(({ applicationType, data }) =>
        this.applicationService.submitApplication(applicationType, data).pipe(
          map(application => ApplicationActions.submitApplicationSuccess({ application })),
          catchError(error => of(ApplicationActions.submitApplicationFailure({ error })))
        )
      )
    )
  );
  
  loadUserApplications$ = createEffect(() =>
    this.actions$.pipe(
      ofType(ApplicationActions.loadUserApplications),
      switchMap(({ page = 0, size = 10 }) =>
        this.applicationService.getUserApplications(page, size).pipe(
          map(applications => ApplicationActions.loadUserApplicationsSuccess({ 
            applications, 
            totalElements: applications.length 
          })),
          catchError(error => of(ApplicationActions.loadUserApplicationsFailure({ error })))
        )
      )
    )
  );
  
  loadApplication$ = createEffect(() =>
    this.actions$.pipe(
      ofType(ApplicationActions.loadApplication),
      switchMap(({ id, applicationType }) =>
        this.applicationService.getApplication(id, applicationType).pipe(
          map(application => ApplicationActions.loadApplicationSuccess({ application })),
          catchError(error => of(ApplicationActions.loadApplicationFailure({ error })))
        )
      )
    )
  );
  
  constructor(
    private actions$: Actions,
    private applicationService: ApplicationService
  ) {}
}
