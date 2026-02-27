package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Invoice;
import org.vv.healthcare.domain.port.out.InvoicePort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.InvoiceEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.InvoiceJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class InvoicePersistenceAdapter implements InvoicePort {

    private final InvoiceJpaRepository repository;

    @Override
    public Invoice save(Invoice invoice) {
        InvoiceEntity entity = toEntity(invoice);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Invoice> findByPatientId(UUID patientId) {
        return repository.findByPatientId(patientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Invoice> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private InvoiceEntity toEntity(Invoice i) {
        return InvoiceEntity.builder()
                .id(i.getId())
                .patientId(i.getPatientId())
                .date(i.getDate())
                .montantTotal(i.getMontantTotal())
                .statut(i.getStatut() != null ? i.getStatut().name() : null)
                .details(i.getDetails() != null ? i.getDetails().stream()
                        .map(d -> InvoiceEntity.InvoiceDetailEmbeddable.builder()
                                .description(d.getDescription())
                                .montant(d.getMontant())
                                .build())
                        .collect(Collectors.toList()) : null)
                .build();
    }

    private Invoice toDomain(InvoiceEntity e) {
        return Invoice.builder()
                .id(e.getId())
                .patientId(e.getPatientId())
                .date(e.getDate())
                .montantTotal(e.getMontantTotal())
                .statut(e.getStatut() != null ? Invoice.Status.valueOf(e.getStatut()) : null)
                .details(e.getDetails() != null ? e.getDetails().stream()
                        .map(d -> Invoice.InvoiceDetail.builder()
                                .description(d.getDescription())
                                .montant(d.getMontant())
                                .build())
                        .collect(Collectors.toList()) : null)
                .build();
    }
}
