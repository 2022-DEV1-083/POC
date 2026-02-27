package org.vv.healthcare.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceEntity {
    @Id
    private UUID id;
    private UUID patientId;
    private LocalDateTime date;
    private Double montantTotal;
    private String statut;

    @ElementCollection
    @CollectionTable(name = "invoice_details", joinColumns = @JoinColumn(name = "invoice_id"))
    private List<InvoiceDetailEmbeddable> details;

    @Embeddable
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvoiceDetailEmbeddable {
        private String description;
        private Double montant;
    }
}
