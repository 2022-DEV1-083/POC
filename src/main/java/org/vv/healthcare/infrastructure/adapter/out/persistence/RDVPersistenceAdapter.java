package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.vv.healthcare.domain.model.RDV;
import org.vv.healthcare.domain.port.out.RDVPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.RDVEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.RDVJpaRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class RDVPersistenceAdapter implements RDVPort {

    private final RDVJpaRepository repository;

    @Override
    public RDV save(RDV rdv) {
        RDVEntity entity = toEntity(rdv);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<RDV> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        return repository.findByDateHeureBetween(start, end).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<RDV> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private RDVEntity toEntity(RDV rdv) {
        return RDVEntity.builder()
                .id(rdv.getId())
                .patientId(rdv.getPatientId())
                .dateHeure(rdv.getDateHeure())
                .motif(rdv.getMotif())
                .statut(rdv.getStatut())
                .build();
    }

    private RDV toDomain(RDVEntity entity) {
        return RDV.builder()
                .id(entity.getId())
                .patientId(entity.getPatientId())
                .dateHeure(entity.getDateHeure())
                .motif(entity.getMotif())
                .statut(entity.getStatut())
                .build();
    }
}
