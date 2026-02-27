package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.RDV;
import org.vv.healthcare.domain.port.in.RDVUseCase;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RDVRestController implements org.vv.healthcare.infrastructure.adapter.in.rest.api.RdvApi {

    private final RDVUseCase rdvUseCase;

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.PageRDV> rdvGet(LocalDate date, Integer page, Integer size) {
        List<RDV> domainRdvs;
        if (date != null) {
            domainRdvs = rdvUseCase.getRDVsByDate(date);
        } else {
            domainRdvs = rdvUseCase.getAllRDVs();
        }
        
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV> rdvs = domainRdvs.stream()
                .map(this::toRestModel)
                .toList();
        
        org.vv.healthcare.infrastructure.adapter.in.rest.model.PageRDV pageDto = new org.vv.healthcare.infrastructure.adapter.in.rest.model.PageRDV();
        pageDto.setContent(rdvs);
        pageDto.setPage(page != null ? page : 0);
        pageDto.setSize(size != null ? size : rdvs.size());
        pageDto.setTotalElements((long) rdvs.size());
        pageDto.setTotalPages(1);
        
        return ResponseEntity.ok(pageDto);
    }

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV> rdvPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.RDVInput rdvInput) {
        RDV rdv = rdvUseCase.createRDV(toDomain(rdvInput));
        return ResponseEntity.status(HttpStatus.CREATED).body(toRestModel(rdv));
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV toRestModel(RDV rdv) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV restRdv = new org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV();
        restRdv.setId(rdv.getId());
        restRdv.setPatientId(rdv.getPatientId());
        restRdv.setDoctorId(rdv.getDoctorId());
        if (rdv.getDateHeure() != null) {
            restRdv.setDateHeure(rdv.getDateHeure().atOffset(ZoneOffset.UTC));
        }
        restRdv.setMotif(rdv.getMotif());
        if (rdv.getStatut() != null) {
            restRdv.setStatut(org.vv.healthcare.infrastructure.adapter.in.rest.model.RDV.StatutEnum.fromValue(rdv.getStatut()));
        }
        return restRdv;
    }

    private RDV toDomain(org.vv.healthcare.infrastructure.adapter.in.rest.model.RDVInput input) {
        return RDV.builder()
                .patientId(input.getPatientId())
                .doctorId(input.getDoctorId())
                .dateHeure(input.getDateHeure() != null ? input.getDateHeure().toLocalDateTime() : null)
                .motif(input.getMotif())
                .build();
    }
}
