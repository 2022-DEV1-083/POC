import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StockItem } from '../models/erp.models';

@Injectable({
  providedIn: 'root'
})
export class StockService {
  private apiUrl = '/api/v1/stock';

  constructor(private http: HttpClient) { }

  getStock(): Observable<StockItem[]> {
    return this.http.get<StockItem[]>(this.apiUrl);
  }

  addStockItem(item: StockItem): Observable<void> {
    return this.http.post<void>(this.apiUrl, item);
  }
}
