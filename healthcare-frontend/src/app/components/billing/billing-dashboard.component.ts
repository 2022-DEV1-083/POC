import { Component, OnInit } from '@angular/core';
import { BillingService } from '../../services/billing.service';
import { PatientService } from '../../services/patient.service';
import { Invoice, Patient } from '../../models/erp.models';

@Component({
  selector: 'app-billing-dashboard',
  templateUrl: './billing-dashboard.component.html',
  styleUrls: ['./billing-dashboard.component.css']
})
export class BillingDashboardComponent implements OnInit {
  invoices: Invoice[] = [];
  patients: Patient[] = [];
  showCreateForm = false;
  
  newInvoice: Invoice = {
    patientId: '',
    date: new Date().toISOString(),
    montantTotal: 0,
    statut: 'EN_ATTENTE',
    details: []
  };

  newDetail = { description: '', montant: 0 };

  constructor(
    private billingService: BillingService,
    private patientService: PatientService
  ) {}

  ngOnInit() {
    this.loadInvoices();
    this.loadPatients();
  }

  loadInvoices() {
    // Note: Pour le dashboard global, on pourrait avoir besoin d'un endpoint sans patientId
    // Mais ici on simule avec les factures existantes
    this.billingService.getPatientInvoices('').subscribe(res => this.invoices = res);
  }

  loadPatients() {
    this.patientService.getPatients().subscribe(res => this.patients = res.content || []);
  }

  addDetail() {
    if (this.newDetail.description && this.newDetail.montant > 0) {
      this.newInvoice.details.push({ ...this.newDetail });
      this.calculateTotal();
      this.newDetail = { description: '', montant: 0 };
    }
  }

  removeDetail(index: number) {
    this.newInvoice.details.splice(index, 1);
    this.calculateTotal();
  }

  calculateTotal() {
    this.newInvoice.montantTotal = this.newInvoice.details.reduce((sum, d) => sum + d.montant, 0);
  }

  saveInvoice() {
    if (!this.newInvoice.patientId || this.newInvoice.details.length === 0) {
      alert('Veuillez sélectionner un patient et ajouter au moins un détail.');
      return;
    }
    this.billingService.createInvoice(this.newInvoice).subscribe(() => {
      this.showCreateForm = false;
      this.newInvoice = {
        patientId: '',
        date: new Date().toISOString(),
        montantTotal: 0,
        statut: 'EN_ATTENTE',
        details: []
      };
      this.loadInvoices();
    });
  }
}
