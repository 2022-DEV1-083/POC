import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Personnel } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class StaffService {
  private apiUrl = '/api/v1/personnel';

  constructor(private http: HttpClient) { }

  getStaff(): Observable<Personnel[]> {
    return this.http.get<Personnel[]>(this.apiUrl);
  }

  registerStaff(personnel: Personnel): Observable<Personnel> {
    return this.http.post<Personnel>(this.apiUrl, personnel);
  }
}
