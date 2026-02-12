package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class Doctor {
    private UUID id;
    private String nom;
    private String prenom;
    private String specialite; // aligné avec l'énum côté REST
    private String matricule;
    private boolean actif;
}
