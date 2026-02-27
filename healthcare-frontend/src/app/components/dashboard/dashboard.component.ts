import { Component, OnInit } from '@angular/core';
import { PatientService } from '../../services/patient.service';
import { StockService } from '../../services/stock.service';
import { ErpService } from '../../services/erp.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  totalPatients = 0;
  lowStockCount = 0;
  staffCount = 0;

  constructor(
    private patientService: PatientService,
    private stockService: StockService,
    private erpService: ErpService
  ) {}

  ngOnInit() {
    this.patientService.getPatients().subscribe(res => this.totalPatients = res.totalElements);
    this.stockService.getStock().subscribe(res => {
      this.lowStockCount = res.filter(i => i.quantite <= i.seuilAlerte).length;
    });
    this.erpService.getStaff().subscribe(res => this.staffCount = res.length);
  }
}
