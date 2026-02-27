package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.vv.healthcare.domain.model.RDV;
import org.vv.healthcare.domain.port.in.RDVUseCase;
import org.vv.healthcare.domain.port.out.RDVPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RDVService implements RDVUseCase {

    private final RDVPort rdvPort;

    @Override
    public RDV createRDV(RDV rdv) {
        if (rdv.getStatut() == null) {
            rdv.setStatut(RDV.StatutRDV.EN_ATTENTE.name());
        }
        return rdvPort.save(rdv);
    }

    @Override
    public List<RDV> getRDVsByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return rdvPort.findByDateBetween(start, end);
    }

    @Override
    public List<RDV> getAllRDVs() {
        return rdvPort.findAll();
    }
}
