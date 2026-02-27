import { Component, OnInit } from '@angular/core';
import { LabService } from '../../services/lab.service';
import { PatientService } from '../../services/patient.service';
import { StaffService } from '../../services/staff.service';
import { Patient, Personnel } from '../../models/erp.models';

@Component({
  selector: 'app-lab-dashboard',
  templateUrl: './lab-dashboard.component.html',
  styleUrls: ['./lab-dashboard.component.css']
})
export class LabDashboardComponent implements OnInit {
  analyses: any[] = [];
  patients: Patient[] = [];
  doctors: Personnel[] = [];
  showRequestForm = false;
  selectedAnalysis: any = null;

  newRequest = {
    patientId: '',
    doctorId: '',
    typeAnalyse: ''
  };

  resultForm = {
    resultat: '',
    unite: '',
    reference: ''
  };

  constructor(
    private labService: LabService,
    private patientService: PatientService,
    private staffService: StaffService
  ) {}

  ngOnInit() {
    this.loadAnalyses();
    this.loadPatients();
    this.loadDoctors();
  }

  loadAnalyses() {
    this.labService.getAnalyses().subscribe(res => this.analyses = res);
  }

  loadPatients() {
    this.patientService.getPatients().subscribe(res => this.patients = res.content || []);
  }

  loadDoctors() {
    this.staffService.getStaff().subscribe(res => this.doctors = res.filter(p => p.role === 'MEDECIN'));
  }

  saveRequest() {
    this.labService.requestAnalysis(this.newRequest).subscribe(() => {
      this.showRequestForm = false;
      this.newRequest = { patientId: '', doctorId: '', typeAnalyse: '' };
      this.loadAnalyses();
    });
  }

  openResultModal(analysis: any) {
    this.selectedAnalysis = analysis;
    this.resultForm = { resultat: '', unite: '', reference: '' };
  }

  saveResults() {
    if (!this.selectedAnalysis) return;
    this.labService.submitResults(this.selectedAnalysis.id, this.resultForm).subscribe(() => {
      this.selectedAnalysis = null;
      this.loadAnalyses();
    });
  }

  getPatientName(id: string) {
    const p = this.patients.find(p => p.id === id);
    return p ? `${p.nom} ${p.prenom}` : id;
  }
}
