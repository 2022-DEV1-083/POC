package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class LabAnalysis {
    public enum Statut { DEMANDE, EN_COURS, TERMINE }
    
    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private String typeAnalyse;
    private LocalDateTime dateDemande;
    private LocalDateTime dateResultat;
    private String resultat;
    private String unite;
    private String valeursReference;
    private Statut statut;
}
