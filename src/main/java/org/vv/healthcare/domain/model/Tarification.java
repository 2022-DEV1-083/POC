package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class Tarification {
    private UUID id;
    private String codeNGAP;
    private String libelle;
    private Double prix;
    private String categorie;
}
