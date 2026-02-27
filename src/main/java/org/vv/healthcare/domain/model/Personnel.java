package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class Personnel {
    public enum Role { MEDECIN, INFIRMIER, ADMINISTRATIF, MAINTENANCE, NETTOYAGE }

    private UUID id;
    private String code;
    private String nom;
    private String prenom;
    private Role role;
    private String departement;
}
