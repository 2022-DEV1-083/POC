import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PagePatient, Patient } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class PatientService {
  private apiUrl = '/api/v1/patients';

  constructor(private http: HttpClient) { }

  getPatients(query?: string, page = 0, size = 20): Observable<PagePatient> {
    let url = `${this.apiUrl}?page=${page}&size=${size}`;
    if (query) url += `&query=${query}`;
    return this.http.get<PagePatient>(url);
  }

  getPatientById(id: string): Observable<Patient> {
    return this.http.get<Patient>(`${this.apiUrl}/${id}`);
  }

  createPatient(patient: Patient): Observable<Patient> {
    return this.http.post<Patient>(this.apiUrl, patient);
  }
}
