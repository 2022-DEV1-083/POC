import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class LabService {
  private apiUrl = '/api/v1/lab';

  constructor(private http: HttpClient) { }

  getAnalyses(patientId?: string): Observable<any[]> {
    let url = `${this.apiUrl}/analyses`;
    if (patientId) url += `?patientId=${patientId}`;
    return this.http.get<any[]>(url);
  }

  requestAnalysis(request: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/request`, request);
  }

  submitResults(id: string, results: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/results/${id}`, results);
  }
}
