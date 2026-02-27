import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Admission, PageAdmission, Room, PageRoom } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class AdmissionService {
  private admissionsUrl = '/api/v1/admissions';
  private roomsUrl = '/api/v1/rooms';

  constructor(private http: HttpClient) { }

  getAdmissions(page = 0, size = 20): Observable<PageAdmission> {
    return this.http.get<PageAdmission>(`${this.admissionsUrl}?page=${page}&size=${size}`);
  }

  admitPatient(admission: any): Observable<void> {
    return this.http.post<void>(this.admissionsUrl, admission);
  }

  getRooms(page = 0, size = 50): Observable<PageRoom> {
    return this.http.get<PageRoom>(`${this.roomsUrl}?page=${page}&size=${size}`);
  }
}
