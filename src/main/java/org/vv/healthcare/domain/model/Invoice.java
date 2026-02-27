package org.vv.healthcare.domain.model;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class Invoice {
    public enum Status { EN_ATTENTE, PAYE, ANNULE }

    private UUID id;
    private UUID patientId;
    private LocalDateTime date;
    private Double montantTotal;
    private Status statut;
    private List<InvoiceDetail> details;

    @Data
    @Builder
    public static class InvoiceDetail {
        private String description;
        private Double montant;
    }
}
