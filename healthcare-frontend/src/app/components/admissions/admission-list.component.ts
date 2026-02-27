import { Component, OnInit } from '@angular/core';
import { AdmissionService } from '../../services/admission.service';
import { PatientService } from '../../services/patient.service';
import { Admission, Room, Patient } from '../../models/erp.models';

@Component({
  selector: 'app-admission-list',
  templateUrl: './admission-list.component.html',
  styleUrls: ['./admission-list.component.css']
})
export class AdmissionListComponent implements OnInit {
  admissions: Admission[] = [];
  rooms: Room[] = [];
  patients: Patient[] = [];
  showCreateForm = false;

  newAdmission: any = {
    patientId: '',
    roomId: '',
    motif: ''
  };

  constructor(
    private admissionService: AdmissionService,
    private patientService: PatientService
  ) {}

  ngOnInit() {
    this.loadAdmissions();
    this.loadRooms();
    this.loadPatients();
  }

  loadAdmissions() {
    this.admissionService.getAdmissions().subscribe(res => this.admissions = res.content || []);
  }

  loadRooms() {
    this.admissionService.getRooms().subscribe(res => this.rooms = res.content || []);
  }

  loadPatients() {
    this.patientService.getPatients().subscribe(res => this.patients = res.content || []);
  }

  saveAdmission() {
    if (!this.newAdmission.patientId || !this.newAdmission.roomId) {
      alert('Veuillez sélectionner un patient et une chambre.');
      return;
    }
    this.admissionService.admitPatient(this.newAdmission).subscribe(() => {
      this.showCreateForm = false;
      this.newAdmission = { patientId: '', roomId: '', motif: '' };
      this.loadAdmissions();
      this.loadRooms();
    });
  }

  getRoomNumber(roomId: string): string {
    return this.rooms.find(r => r.id === roomId)?.numero || roomId;
  }

  getPatientName(patientId: string): string {
    const p = this.patients.find(p => p.id === patientId);
    return p ? `${p.nom} ${p.prenom}` : patientId;
  }
}
