package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity
@Table(name = "tarifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TarificationEntity {
    @Id
    private UUID id;
    private String codeNGAP;
    private String libelle;
    private Double prix;
    private String categorie;
}
