import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { RouterModule, Routes } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { AppComponent } from './app.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { PatientListComponent } from './components/patients/patient-list.component';
import { StockListComponent } from './components/stock/stock-list.component';
import { StaffListComponent } from './components/staff/staff-list.component';
import { RdvListComponent } from './components/rdv/rdv-list.component';
import { BillingDashboardComponent } from './components/billing/billing-dashboard.component';
import { AdmissionListComponent } from './components/admissions/admission-list.component';
import { LabDashboardComponent } from './components/lab/lab-dashboard.component';

const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'patients', component: PatientListComponent },
  { path: 'stock', component: StockListComponent },
  { path: 'personnel', component: StaffListComponent },
  { path: 'rdv', component: RdvListComponent },
  { path: 'facturation', component: BillingDashboardComponent },
  { path: 'admissions', component: AdmissionListComponent },
  { path: 'labo', component: LabDashboardComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  declarations: [
    AppComponent,
    DashboardComponent,
    PatientListComponent,
    StockListComponent,
    StaffListComponent,
    RdvListComponent,
    BillingDashboardComponent,
    AdmissionListComponent,
    LabDashboardComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    RouterModule.forRoot(routes)
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
