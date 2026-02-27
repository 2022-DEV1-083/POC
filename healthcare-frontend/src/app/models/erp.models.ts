export interface Patient {
  id?: string;
  cin: string;
  nom: string;
  prenom: string;
  dateNaissance?: string;
  regimeCNAM?: 'FILIERE_PUBLIQUE' | 'FILIERE_PRIVEE' | 'SYSTEME_REBOURSEMENT';
  identifiantLabes?: string;
  identifiantUnique?: string;
  antecedents?: string;
  allergies?: string;
  groupeSanguin?: string;
}

export interface Consultation {
  id?: string;
  patientId: string;
  doctorId: string;
  date?: string;
  observations?: string;
  diagnostic?: string;
  prescriptionText?: string;
  poids?: number;
  tension?: string;
  temperature?: number;
  frequenceCardiaque?: number;
}

export interface PagePatient {
  content: Patient[];
  totalElements: number;
  totalPages: number;
  size: number;
  page: number;
}

export interface RDV {
  id?: string;
  patientId: string;
  doctorId: string;
  dateHeure: string;
  motif?: string;
  statut?: 'CONFIRME' | 'ANNULE' | 'EN_ATTENTE' | 'TERMINE';
}

export interface StockItem {
  id?: string;
  code: string;
  nom: string;
  categorie: 'MEDICAMENT' | 'APPAREIL' | 'CONSOMMABLE';
  quantite: number;
  seuilAlerte: number;
  emplacement?: string;
}

export interface Personnel {
  id?: string;
  code?: string;
  nom: string;
  prenom: string;
  role: 'MEDECIN' | 'INFIRMIER' | 'ADMINISTRATIF' | 'MAINTENANCE' | 'NETTOYAGE';
  departement?: string;
}

export interface Invoice {
  id?: string;
  patientId: string;
  date: string;
  montantTotal: number;
  statut: 'EN_ATTENTE' | 'PAYE' | 'ANNULE';
  details: InvoiceDetail[];
}

export interface Admission {
  id?: string;
  patientId: string;
  roomId: string;
  dateEntree?: string;
  dateSortiePrevue?: string;
  motif?: string;
  statut?: 'EN_COURS' | 'TERMINE' | 'TRANSFERE';
}

export interface Room {
  id?: string;
  numero: string;
  type?: 'CONSULTATION' | 'BLOC' | 'HOSPITALISATION' | 'REANIMATION' | 'URGENCE';
  occupee?: boolean;
  capacite?: number;
}

export interface PageAdmission {
  content: Admission[];
  totalElements: number;
  totalPages: number;
  size: number;
  page: number;
}

export interface PageRoom {
  content: Room[];
  totalElements: number;
  totalPages: number;
  size: number;
  page: number;
}
