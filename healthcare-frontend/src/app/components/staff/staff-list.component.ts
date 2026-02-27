import { Component, OnInit } from '@angular/core';
import { StaffService } from '../../services/staff.service';
import { Personnel } from '../../models/erp.models';

@Component({
  selector: 'app-staff-list',
  templateUrl: './staff-list.component.html',
  styleUrls: ['./staff-list.component.css']
})
export class StaffListComponent implements OnInit {
  staff: Personnel[] = [];
  showCreateForm = false;
  
  newStaff: Personnel = {
    nom: '',
    prenom: '',
    role: 'MEDECIN',
    departement: ''
  };

  constructor(private staffService: StaffService) {}

  ngOnInit() {
    this.loadStaff();
  }

  loadStaff() {
    this.staffService.getStaff().subscribe(res => this.staff = res);
  }

  saveStaff() {
    if (!this.newStaff.nom || !this.newStaff.prenom) {
      alert('Veuillez remplir le nom et le prénom.');
      return;
    }
    this.staffService.registerStaff(this.newStaff).subscribe(() => {
      this.showCreateForm = false;
      this.newStaff = {
        nom: '',
        prenom: '',
        role: 'MEDECIN',
        departement: ''
      };
      this.loadStaff();
    });
  }
}
