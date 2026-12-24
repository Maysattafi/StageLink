
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AdminUser {
  id: number;
  name: string;
  email: string;
  role: 'STUDENT' | 'COMPANY' | 'ADMIN';
  enabled: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {

  private apiUrl = 'http://localhost:8081/api/admin';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');

    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  getUsers(): Observable<AdminUser[]> {
    return this.http.get<AdminUser[]>(
      `${this.apiUrl}/users`,
      { headers: this.getHeaders() }
    );
  }

  updateUserStatus(
    role: string,
    id: number,
    enabled: boolean
  ): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/users/${role}/${id}/status?enabled=${enabled}`,
      {},
      { headers: this.getHeaders() }
    );
  }

  deleteUser(role: string, id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/users/${role}/${id}`,
      { headers: this.getHeaders() }
    );
  }
}
