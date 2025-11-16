import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AccountApplicationRequest,
  VehicleLoanApplicationRequest,
  ApplicationResponse,
  ApplicationListItem,
  ApplicationStatus
} from '../models/application.model';

@Injectable({
  providedIn: 'root'
})
export class ApplicationService {
  private apiUrl = `${environment.apiUrl}${environment.endpoints.applications}`;

  constructor(private http: HttpClient) {}

  // Account Opening Applications
  submitAccountApplication(application: AccountApplicationRequest): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/account`, application);
  }

  getAccountApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/account/${id}`);
  }

  // Vehicle Loan Applications
  submitVehicleLoanApplication(application: VehicleLoanApplicationRequest): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/vehicle-loan`, application);
  }

  getVehicleLoanApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/vehicle-loan/${id}`);
  }

  // Personal Loan Applications
  submitPersonalLoanApplication(application: any): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/personal-loan`, application);
  }

  getPersonalLoanApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/personal-loan/${id}`);
  }

  // Home Equity Applications
  submitHomeEquityApplication(application: any): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/home-equity`, application);
  }

  getHomeEquityApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/home-equity/${id}`);
  }

  // Credit Card Applications
  submitCreditCardApplication(application: any): Observable<ApplicationResponse> {
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/credit-card`, application);
  }

  getCreditCardApplication(id: number): Observable<ApplicationResponse> {
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/credit-card/${id}`);
  }

  // Generic Application Methods
  
  // Generic submit method for any application type
  submitApplication(applicationType: string, data: any): Observable<ApplicationResponse> {
    const endpoint = this.getEndpointForType(applicationType);
    return this.http.post<ApplicationResponse>(`${this.apiUrl}/${endpoint}`, data);
  }
  
  // Generic get method for any application type
  getApplication(id: number, applicationType: string): Observable<ApplicationResponse> {
    const endpoint = this.getEndpointForType(applicationType);
    return this.http.get<ApplicationResponse>(`${this.apiUrl}/${endpoint}/${id}`);
  }
  
  private getEndpointForType(applicationType: string): string {
    switch(applicationType) {
      case 'account-opening': return 'account';
      case 'credit-card': return 'credit-card';
      case 'vehicle-loan': return 'vehicle-loan';
      case 'personal-loan': return 'personal-loan';
      case 'home-equity': return 'home-equity';
      default: return applicationType;
    }
  }
  
  getUserApplications(page: number = 0, size: number = 10): Observable<ApplicationListItem[]> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<ApplicationListItem[]>(`${this.apiUrl}/my-applications`, { params });
  }

  getAllApplications(
    page: number = 0, 
    size: number = 10,
    status?: ApplicationStatus,
    type?: string
  ): Observable<ApplicationListItem[]> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (status) {
      params = params.set('status', status);
    }
    if (type) {
      params = params.set('type', type);
    }
    
    return this.http.get<ApplicationListItem[]>(`${this.apiUrl}/all`, { params });
  }

  reviewApplication(
    id: number, 
    type: string,
    status: ApplicationStatus, 
    notes: string
  ): Observable<ApplicationResponse> {
    return this.http.put<ApplicationResponse>(
      `${this.apiUrl}/${type}/${id}/review`,
      { status, reviewNotes: notes }
    );
  }

  withdrawApplication(id: number, type: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${type}/${id}`);
  }

  // Document Upload
  uploadDocument(applicationId: number, type: string, file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('applicationId', applicationId.toString());
    formData.append('applicationType', type);
    
    return this.http.post(`${this.apiUrl}/documents/upload`, formData);
  }

  getDocuments(applicationId: number, type: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/documents/${type}/${applicationId}`);
  }

  downloadDocument(documentId: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/documents/${documentId}/download`, {
      responseType: 'blob'
    });
  }
}
