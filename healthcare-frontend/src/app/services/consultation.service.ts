import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Consultation } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class ConsultationService {
  private apiUrl = '/api/v1/consultations';

  constructor(private http: HttpClient) { }

  getConsultations(patientId?: string, page = 0, size = 20): Observable<any> {
    let url = `${this.apiUrl}?page=${page}&size=${size}`;
    if (patientId) url += `&patientId=${patientId}`;
    return this.http.get<any>(url);
  }

  createConsultation(consultation: Consultation): Observable<Consultation> {
    return this.http.post<Consultation>(this.apiUrl, consultation);
  }
}
