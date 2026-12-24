import { Injectable } from '@angular/core';
import { HttpClient,HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Offer } from '../models/offer.model';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class OfferService {

  private apiUrl = 'http://localhost:8081/api/offers';

  constructor(private http: HttpClient) {}

  getAllOffers(
    page: number = 0,
    size: number = 10
  ): Observable<PageResponse<Offer>> {

    return this.http.get<PageResponse<Offer>>(
      `${this.apiUrl}?page=${page}&size=${size}`
    );
  }

  getOfferById(id: number): Observable<Offer> {

    return this.http.get<Offer>(
      `${this.apiUrl}/${id}`
    );
  }
  createOffer(data: Omit<Offer, 'id' | 'companyName' | 'status'>): Observable<Offer> {

    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.post<Offer>(
      this.apiUrl,
      data,
      { headers }
    );
  }
  getMyOffers(): Observable<Offer[]> {
    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.get<Offer[]>(
      `${this.apiUrl}/my`,
      { headers }
    );
  }
  updateOffer(
    id: number,
    data: Omit<Offer, 'id' | 'companyName' | 'status'>
  ): Observable<Offer> {

    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.put<Offer>(
      `${this.apiUrl}/${id}`,
      data,
      { headers }
    );
  }

  deleteOffer(id: number): Observable<void> {
    const token = localStorage.getItem('token');

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.delete<void>(
      `${this.apiUrl}/${id}`,
      { headers }
    );
  }
}
