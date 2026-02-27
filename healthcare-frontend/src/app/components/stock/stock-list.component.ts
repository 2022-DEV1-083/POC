import { Component, OnInit } from '@angular/core';
import { StockService } from '../../services/stock.service';
import { StockItem } from '../../models/erp.models';

@Component({
  selector: 'app-stock-list',
  templateUrl: './stock-list.component.html',
  styleUrls: ['./stock-list.component.css']
})
export class StockListComponent implements OnInit {
  stock: StockItem[] = [];
  lowStockCount = 0;
  showCreateForm = false;
  
  newItem: StockItem = {
    code: '',
    nom: '',
    categorie: 'MEDICAMENT',
    quantite: 0,
    seuilAlerte: 5,
    emplacement: ''
  };

  constructor(private stockService: StockService) {}

  ngOnInit() {
    this.loadStock();
  }

  loadStock() {
    this.stockService.getStock().subscribe(res => {
      this.stock = res;
      this.lowStockCount = this.stock.filter(i => i.quantite <= i.seuilAlerte).length;
    });
  }

  saveItem() {
    if (!this.newItem.code || !this.newItem.nom) {
      alert('Veuillez remplir le code et le nom.');
      return;
    }
    this.stockService.addStockItem(this.newItem).subscribe(() => {
      this.showCreateForm = false;
      this.newItem = {
        code: '',
        nom: '',
        categorie: 'MEDICAMENT',
        quantite: 0,
        seuilAlerte: 5,
        emplacement: ''
      };
      this.loadStock();
    });
  }
}
