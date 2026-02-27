import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Invoice } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class BillingService {
  private apiUrl = '/api/v1/facturation/factures';

  constructor(private http: HttpClient) { }

  getPatientInvoices(patientId: string): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.apiUrl}?patientId=${patientId}`);
  }

  createInvoice(invoice: Invoice): Observable<Invoice> {
    return this.http.post<Invoice>(this.apiUrl, invoice);
  }
}
