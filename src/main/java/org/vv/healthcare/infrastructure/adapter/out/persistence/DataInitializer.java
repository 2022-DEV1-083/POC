package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.*;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.*;
import java.time.LocalDate;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PatientJpaRepository patientRepository;
    private final ConsultationJpaRepository consultationRepository;
    private final TarificationJpaRepository tarificationRepository;
    private final InvoiceJpaRepository invoiceRepository;
    private final StockItemJpaRepository stockRepository;
    private final PersonnelJpaRepository personnelRepository;
    private final RDVJpaRepository rdvRepository;
    private final RoomJpaRepository roomRepository;
    private final LabAnalysisJpaRepository labRepository;

    @Override
    public void run(String... args) throws Exception {
        if (patientRepository.count() == 0) {
            List<PatientEntity> patients = new ArrayList<>();
            String[] noms = {"Trabelsi", "Ben Ali", "Mejri", "Gharbi", "Mansouri", "Hammami", "Dridi", "Zidi", "Ayari", "Saidi"};
            String[] prenoms = {"Ahmed", "Sami", "Amira", "Yassine", "Fatma", "Mohamed", "Olfa", "Hedi", "Rim", "Anis"};
            String[] regimes = {"FILIERE_PUBLIQUE", "FILIERE_PRIVEE", "SYSTEME_REBOURSEMENT"};
            String[] groupes = {"A+", "O+", "B+", "AB+", "O-", "A-", "B-", "AB-"};

            // 10 Patients
            for (int i = 0; i < 10; i++) {
                PatientEntity p = PatientEntity.builder()
                        .id(UUID.randomUUID())
                        .cin(String.format("%08d", 10000000 + i))
                        .nom(noms[i])
                        .prenom(prenoms[i])
                        .dateNaissance(LocalDate.now().minusYears(20 + i))
                        .regimeCNAM(regimes[i % 3])
                        .identifiantUnique("PAT-2026-" + String.format("%05d", i + 1))
                        .groupeSanguin(groupes[i % 8])
                        .allergies(i % 3 == 0 ? "Pénicilline" : "Aucune")
                        .antecedents(i % 2 == 0 ? "Hypertension artérielle" : "RAS")
                        .build();
                patients.add(p);
            }
            patientRepository.saveAll(patients);
            System.out.println("[DATA_LOADER] 10 patients chargés.");

            // Tarification NGAP Tunisienne
            tarificationRepository.saveAll(List.of(
                TarificationEntity.builder().id(UUID.randomUUID()).codeNGAP("C").libelle("Consultation Généraliste").prix(45.0).categorie("Consultation").build(),
                TarificationEntity.builder().id(UUID.randomUUID()).codeNGAP("CS").libelle("Consultation Spécialiste").prix(60.0).categorie("Consultation").build(),
                TarificationEntity.builder().id(UUID.randomUUID()).codeNGAP("BIO").libelle("Prélèvement Sanguin").prix(15.0).categorie("Laboratoire").build(),
                TarificationEntity.builder().id(UUID.randomUUID()).codeNGAP("RAD").libelle("Radiographie Thorax").prix(80.0).categorie("Imagerie").build()
            ));
            System.out.println("[DATA_LOADER] Tarification NGAP chargée.");

            // Personnel Médical
            List<PersonnelEntity> staff = new ArrayList<>();
            staff.add(PersonnelEntity.builder().id(UUID.randomUUID()).code("DOC-001").nom("Ben Hamida").prenom("Sami").role("MEDECIN").departement("Cardiologie").build());
            staff.add(PersonnelEntity.builder().id(UUID.randomUUID()).code("DOC-002").nom("Drissi").prenom("Amel").role("MEDECIN").departement("Pédiatrie").build());
            staff.add(PersonnelEntity.builder().id(UUID.randomUUID()).code("INF-001").nom("Zidi").prenom("Monia").role("INFIRMIER").departement("Urgences").build());
            staff.add(PersonnelEntity.builder().id(UUID.randomUUID()).code("ADM-001").nom("Mejri").prenom("Karim").role("ADMINISTRATIF").departement("Accueil").build());
            personnelRepository.saveAll(staff);
            System.out.println("[DATA_LOADER] 4 membres du personnel chargés.");

            // RDVs
            UUID doctorId = staff.get(0).getId();
            for (int i = 0; i < 5; i++) {
                rdvRepository.save(RDVEntity.builder()
                        .id(UUID.randomUUID())
                        .patientId(patients.get(i).getId())
                        .dateHeure(LocalDateTime.now().plusDays(i).withHour(9 + i).withMinute(0))
                        .motif("Contrôle " + i)
                        .statut("CONFIRME")
                        .build());
            }
            System.out.println("[DATA_LOADER] 5 rendez-vous chargés.");

            // Chambres
            List<RoomEntity> rooms = List.of(
                RoomEntity.builder().id(UUID.randomUUID()).numero("101").type("HOSPITALISATION").occupee(false).capacite(1).build(),
                RoomEntity.builder().id(UUID.randomUUID()).numero("102").type("HOSPITALISATION").occupee(false).capacite(1).build(),
                RoomEntity.builder().id(UUID.randomUUID()).numero("201").type("REANIMATION").occupee(false).capacite(1).build(),
                RoomEntity.builder().id(UUID.randomUUID()).numero("301").type("URGENCE").occupee(false).capacite(4).build(),
                RoomEntity.builder().id(UUID.randomUUID()).numero("B1").type("BLOC").occupee(false).capacite(1).build()
            );
            roomRepository.saveAll(rooms);
            System.out.println("[DATA_LOADER] 5 chambres chargées.");

            // Stock Pharmacie
            stockRepository.saveAll(List.of(
                StockItemEntity.builder().id(UUID.randomUUID()).code("MED-001").nom("Paracétamol 500mg").categorie("MEDICAMENT").quantite(150.0).seuilAlerte(20.0).emplacement("A1").build(),
                StockItemEntity.builder().id(UUID.randomUUID()).code("MED-002").nom("Amoxicilline 1g").categorie("MEDICAMENT").quantite(5.0).seuilAlerte(10.0).emplacement("A2").build(),
                StockItemEntity.builder().id(UUID.randomUUID()).code("CON-001").nom("Seringue 5ml").categorie("CONSOMMABLE").quantite(500.0).seuilAlerte(50.0).emplacement("B1").build(),
                StockItemEntity.builder().id(UUID.randomUUID()).code("APP-001").nom("Tensiomètre Manuel").categorie("APPAREIL").quantite(3.0).seuilAlerte(2.0).emplacement("C1").build()
            ));
            System.out.println("[DATA_LOADER] Stock initial chargé.");

            invoiceRepository.saveAll(List.of(
                InvoiceEntity.builder().id(UUID.randomUUID()).patientId(patients.get(0).getId()).date(LocalDateTime.now().minusDays(1)).montantTotal(120.0).statut("PAYE").details(List.of(InvoiceEntity.InvoiceDetailEmbeddable.builder().description("Consultation + Analyse").montant(120.0).build())).build(),
                InvoiceEntity.builder().id(UUID.randomUUID()).patientId(patients.get(1).getId()).date(LocalDateTime.now().minusDays(2)).montantTotal(45.0).statut("PAYE").details(List.of(InvoiceEntity.InvoiceDetailEmbeddable.builder().description("Consultation").montant(45.0).build())).build(),
                InvoiceEntity.builder().id(UUID.randomUUID()).patientId(patients.get(2).getId()).date(LocalDateTime.now().minusDays(3)).montantTotal(350.0).statut("EN_ATTENTE").details(List.of(InvoiceEntity.InvoiceDetailEmbeddable.builder().description("Hospitalisation 2j").montant(350.0).build())).build()
            ));
            System.out.println("[DATA_LOADER] 3 factures de démo chargées.");

            // Analyses Labo
            labRepository.saveAll(List.of(
                LabAnalysisEntity.builder().id(UUID.randomUUID()).patientId(patients.get(0).getId()).doctorId(staff.get(0).getId()).typeAnalyse("NFS").dateDemande(LocalDateTime.now().minusHours(5)).statut("DEMANDE").build(),
                LabAnalysisEntity.builder().id(UUID.randomUUID()).patientId(patients.get(1).getId()).doctorId(staff.get(1).getId()).typeAnalyse("Glycémie").dateDemande(LocalDateTime.now().minusDays(1)).dateResultat(LocalDateTime.now().minusHours(20)).resultat("0.95").unite("g/L").valeursReference("0.70 - 1.10").statut("TERMINE").build()
            ));
            System.out.println("[DATA_LOADER] 2 analyses de labo chargées.");
        }
    }
}
