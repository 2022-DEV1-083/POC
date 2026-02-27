import { Component, OnInit } from '@angular/core';
import { PatientService } from '../../services/patient.service';
import { StaffService } from '../../services/staff.service';
import { ErpService } from '../../services/erp.service';
import { RDV, Patient, Personnel } from '../../models/erp.models';

@Component({
  selector: 'app-rdv-list',
  templateUrl: './rdv-list.component.html',
  styleUrls: ['./rdv-list.component.css']
})
export class RdvListComponent implements OnInit {
  rdvs: RDV[] = [];
  patients: Patient[] = [];
  doctors: Personnel[] = [];
  showCreateForm = false;
  
  newRDV: RDV = {
    patientId: '',
    doctorId: '',
    dateHeure: '',
    motif: '',
    statut: 'EN_ATTENTE'
  };

  constructor(
    private erpService: ErpService,
    private patientService: PatientService,
    private staffService: StaffService
  ) {}

  ngOnInit() {
    this.loadRDVs();
    this.loadPatients();
    this.loadDoctors();
  }

  loadRDVs() {
    this.erpService.getRDVs().subscribe(res => this.rdvs = res.content || []);
  }

  loadPatients() {
    this.patientService.getPatients().subscribe(res => this.patients = res.content || []);
  }

  loadDoctors() {
    this.staffService.getStaff().subscribe(res => {
      this.doctors = res.filter(p => p.role === 'MEDECIN');
    });
  }

  saveRDV() {
    if (!this.newRDV.patientId || !this.newRDV.doctorId || !this.newRDV.dateHeure) {
      alert('Veuillez remplir tous les champs obligatoires.');
      return;
    }
    this.erpService.createRDV(this.newRDV).subscribe(() => {
      this.showCreateForm = false;
      this.newRDV = {
        patientId: '',
        doctorId: '',
        dateHeure: '',
        motif: '',
        statut: 'EN_ATTENTE'
      };
      this.loadRDVs();
    });
  }
}
