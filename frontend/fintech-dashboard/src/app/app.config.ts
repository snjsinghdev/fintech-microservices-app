import { ApplicationConfig, provideZoneChangeDetection, isDevMode } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors, HTTP_INTERCEPTORS } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { provideStore } from '@ngrx/store';
import { provideEffects } from '@ngrx/effects';
import { provideStoreDevtools } from '@ngrx/store-devtools';
import { FormlyModule } from '@ngx-formly/core';
import { FormlyMaterialModule } from '@ngx-formly/material';
import { importProvidersFrom } from '@angular/core';

import { routes } from './app.routes';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';
import { ErrorInterceptor } from './core/interceptors/error.interceptor';

// NgRx reducers
import { formConfigReducer } from './store/form-config/form-config.reducer';
import { applicationReducer } from './store/applications/application.reducer';

// NgRx effects
import { FormConfigEffects } from './store/form-config/form-config.effects';
import { ApplicationEffects } from './store/applications/application.effects';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(),
    provideAnimations(),
    
    // NgRx Store configuration
    provideStore({
      formConfig: formConfigReducer,
      application: applicationReducer
    }),
    
    // NgRx Effects
    provideEffects([FormConfigEffects, ApplicationEffects]),
    
    // NgRx DevTools (only in development)
    provideStoreDevtools({
      maxAge: 25,
      logOnly: !isDevMode(),
      autoPause: true,
      trace: false,
      traceLimit: 75
    }),
    
    // Formly configuration
    importProvidersFrom(
      FormlyModule.forRoot({
        validationMessages: [
          { name: 'required', message: 'This field is required' },
          { name: 'email', message: 'Please enter a valid email address' },
          { name: 'minLength', message: 'Must be at least {{min}} characters' },
          { name: 'maxLength', message: 'Cannot exceed {{max}} characters' },
          { name: 'min', message: 'Value must be at least {{min}}' },
          { name: 'max', message: 'Value cannot exceed {{max}}' },
          { name: 'pattern', message: 'Invalid format' }
        ],
        extras: {
          lazyRender: true,
          resetFieldOnHide: true,
          showError: (field: any) => {
            return field.formControl?.invalid && (field.formControl?.dirty || field.formControl?.touched);
          }
        }
      }),
      FormlyMaterialModule
    ),
    
    // HTTP Interceptors
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ErrorInterceptor,
      multi: true
    }
  ]
};
