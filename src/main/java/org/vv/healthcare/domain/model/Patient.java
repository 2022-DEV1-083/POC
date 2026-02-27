package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class Patient {
    private UUID id;
    private String cin;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String identifiantLabes;
    private String regimeCNAM;
    private String identifiantUnique;
    private String antecedents;
    private String allergies;
    private String groupeSanguin;
}
