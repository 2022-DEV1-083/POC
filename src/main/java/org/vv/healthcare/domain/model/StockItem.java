package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class StockItem {
    public enum Category { MEDICAMENT, APPAREIL, CONSOMMABLE }
    
    private UUID id;
    private String code;
    private String nom;
    private Category categorie;
    private Double quantite;
    private Double seuilAlerte;
    private String emplacement;
}
