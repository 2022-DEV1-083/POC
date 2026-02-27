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
@Table(name = "stock_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockItemEntity {
    @Id
    private UUID id;
    private String code;
    private String nom;
    private String categorie;
    private Double quantite;
    private Double seuilAlerte;
    private String emplacement;
}
