import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Personnel } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class ErpService {
  constructor(private http: HttpClient) { }

  // Staff
  getStaff(role?: string): Observable<Personnel[]> {
    let url = '/api/v1/personnel';
    if (role) url += `?role=${role}`;
    return this.http.get<Personnel[]>(url);
  }

  registerStaff(p: Personnel): Observable<void> {
    return this.http.post<void>('/api/v1/personnel', p);
  }

  // Billing
  getInvoices(patientId?: string): Observable<any[]> {
    let url = '/api/v1/facturation/factures';
    if (patientId) url += `?patientId=${patientId}`;
    return this.http.get<any[]>(url);
  }

  generateInvoice(invoice: any): Observable<any> {
    return this.http.post<any>('/api/v1/facturation/factures', invoice);
  }

  // RDV
  getRDVs(date?: string): Observable<any> {
    let url = '/api/v1/rdv';
    if (date) url += `?date=${date}`;
    return this.http.get<any>(url);
  }

  createRDV(rdv: any): Observable<any> {
    return this.http.post<any>('/api/v1/rdv', rdv);
  }
}
