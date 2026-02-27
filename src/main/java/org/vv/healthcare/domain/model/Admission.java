package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class Admission {
    public enum Statut { EN_COURS, TERMINE, TRANSFERE }
    
    private UUID id;
    private UUID patientId;
    private UUID roomId;
    private LocalDateTime dateEntree;
    private LocalDateTime dateSortiePrevue;
    private String motif;
    private Statut statut;
}
