import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FormConfiguration } from '../models/form-configuration.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class FormConfigService {
  private apiUrl = `${environment.apiUrl}/api/forms`;
  
  constructor(private http: HttpClient) {}
  
  getFormConfiguration(formType: string): Observable<FormConfiguration> {
    return this.http.get<FormConfiguration>(`${this.apiUrl}/${formType}`);
  }
  
  getAllFormConfigurations(): Observable<Record<string, FormConfiguration>> {
    return this.http.get<Record<string, FormConfiguration>>(this.apiUrl);
  }
  
  reloadConfiguration(formType: string): Observable<string> {
    return this.http.post(`${this.apiUrl}/reload/${formType}`, {}, { responseType: 'text' });
  }
  
  reloadAllConfigurations(): Observable<string> {
    return this.http.post(`${this.apiUrl}/reload`, {}, { responseType: 'text' });
  }
}
