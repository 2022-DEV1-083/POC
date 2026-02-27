package org.vv.healthcare.infrastructure.adapter.out.memory;

import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.RDV;
import org.vv.healthcare.domain.port.out.RDVPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryRDVAdapter implements RDVPort {

    private final ConcurrentHashMap<UUID, RDV> store = new ConcurrentHashMap<>();

    @Override
    public RDV save(RDV rdv) {
        UUID id = rdv.getId() != null ? rdv.getId() : UUID.randomUUID();
        RDV toSave = RDV.builder()
                .id(id)
                .patientId(rdv.getPatientId())
                .doctorId(rdv.getDoctorId())
                .dateHeure(rdv.getDateHeure())
                .motif(rdv.getMotif())
                .statut(rdv.getStatut())
                .build();
        store.put(id, toSave);
        return toSave;
    }

    @Override
    public List<RDV> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        return store.values().stream()
                .filter(r -> !r.getDateHeure().isBefore(start) && !r.getDateHeure().isAfter(end))
                .collect(Collectors.toList());
    }

    @Override
    public List<RDV> findAll() {
        return store.values().stream().collect(Collectors.toList());
    }
}
