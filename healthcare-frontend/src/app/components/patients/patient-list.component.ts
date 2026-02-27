import { Component, OnInit } from '@angular/core';
import { PatientService } from '../../services/patient.service';
import { BillingService } from '../../services/billing.service';
import { ConsultationService } from '../../services/consultation.service';
import { StaffService } from '../../services/staff.service';
import { Patient, Invoice, Consultation, Personnel } from '../../models/erp.models';

@Component({
  selector: 'app-patient-list',
  templateUrl: './patient-list.component.html',
  styleUrls: ['./patient-list.component.css']
})
export class PatientListComponent implements OnInit {
  patients: Patient[] = [];
  searchQuery = '';
  showCreateForm = false;
  newPatient: Patient = { cin: '', nom: '', prenom: '', regimeCNAM: 'FILIERE_PUBLIQUE' };
  
  // Détails Patient & DME
  selectedPatient: Patient | null = null;
  patientInvoices: Invoice[] = [];
  patientConsultations: Consultation[] = [];
  doctors: Personnel[] = [];
  showDetailsModal = false;
  activeTab: 'INFO' | 'DME' | 'FINANCE' = 'INFO';

  // Nouvelle Consultation
  showConsultationForm = false;
  newConsultation: Consultation = {
    patientId: '',
    doctorId: '',
    observations: '',
    diagnostic: '',
    prescriptionText: '',
    poids: 0,
    tension: '',
    temperature: 37,
    frequenceCardiaque: 70
  };

  constructor(
    private patientService: PatientService,
    private billingService: BillingService,
    private consultationService: ConsultationService,
    private staffService: StaffService
  ) {}

  ngOnInit() {
    this.loadPatients();
    this.loadDoctors();
  }

  loadPatients() {
    this.patientService.getPatients(this.searchQuery).subscribe(res => {
      this.patients = res.content || [];
    });
  }

  loadDoctors() {
    this.staffService.getStaff().subscribe(res => {
      this.doctors = res.filter(p => p.role === 'MEDECIN');
    });
  }

  savePatient() {
    if (this.newPatient.cin?.length !== 8) {
      alert('Le CIN doit comporter 8 chiffres');
      return;
    }
    this.patientService.createPatient(this.newPatient).subscribe(() => {
      this.showCreateForm = false;
      this.newPatient = { cin: '', nom: '', prenom: '', regimeCNAM: 'FILIERE_PUBLIQUE' };
      this.loadPatients();
    });
  }

  viewDetails(patient: Patient) {
    if (!patient.id) return;
    this.patientService.getPatientById(patient.id).subscribe(res => {
      this.selectedPatient = res;
      this.showDetailsModal = true;
      this.activeTab = 'INFO';
      this.loadInvoices(patient.id!);
      this.loadConsultations(patient.id!);
    });
  }

  loadInvoices(patientId: string) {
    this.billingService.getPatientInvoices(patientId).subscribe(res => {
      this.patientInvoices = res;
    });
  }

  loadConsultations(patientId: string) {
    this.consultationService.getConsultations(patientId).subscribe(res => {
      this.patientConsultations = res.content || [];
    });
  }

  saveConsultation() {
    if (!this.selectedPatient?.id) return;
    this.newConsultation.patientId = this.selectedPatient.id;
    if (!this.newConsultation.doctorId) {
      alert('Veuillez sélectionner un médecin');
      return;
    }
    this.consultationService.createConsultation(this.newConsultation).subscribe(() => {
      this.showConsultationForm = false;
      this.newConsultation = {
        patientId: '',
        doctorId: '',
        observations: '',
        diagnostic: '',
        prescriptionText: '',
        poids: 0,
        tension: '',
        temperature: 37,
        frequenceCardiaque: 70
      };
      this.loadConsultations(this.selectedPatient!.id!);
    });
  }

  closeModal() {
    this.showDetailsModal = false;
    this.selectedPatient = null;
    this.patientInvoices = [];
    this.patientConsultations = [];
    this.showConsultationForm = false;
  }
}
