import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ApplicationRequest,
  ApplicationResponse
} from '../models/application.model';

@Injectable({
  providedIn: 'root'
})
export class ApplicationService {

  private apiUrl = 'http://localhost:8081/api/applications';

  constructor(private http: HttpClient) {}
  getMyApplications(): Observable<ApplicationResponse[]> {

    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.get<ApplicationResponse[]>(
      `${this.apiUrl}/my`,
      { headers }
    );
  }

  getCompanyApplications(): Observable<ApplicationResponse[]> {
    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.get<ApplicationResponse[]>(
      `${this.apiUrl}/company`,
      { headers }
    );
  }

  updateApplicationStatus(
    id: number,
    status: 'ACCEPTED' | 'REJECTED'
  ): Observable<ApplicationResponse> {

    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.put<ApplicationResponse>(
      `${this.apiUrl}/${id}/status?status=${status}`,
      {},
      { headers }
    );
  }


  apply(data: ApplicationRequest): Observable<ApplicationResponse> {

    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.post<ApplicationResponse>(
      this.apiUrl,
      data,
      { headers }
    );
  }
}
