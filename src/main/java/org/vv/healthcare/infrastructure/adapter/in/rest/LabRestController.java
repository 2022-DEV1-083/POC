package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vv.healthcare.domain.model.LabAnalysis;
import org.vv.healthcare.domain.port.in.LabUseCase;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/lab")
@RequiredArgsConstructor
public class LabRestController {

    private final LabUseCase labUseCase;

    @GetMapping("/analyses")
    public ResponseEntity<List<LabAnalysisDto>> getAnalyses(@RequestParam(required = false) UUID patientId) {
        List<LabAnalysis> domainList = (patientId != null) ? labUseCase.getPatientAnalyses(patientId) : labUseCase.getAllAnalyses();
        return ResponseEntity.ok(domainList.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @PostMapping("/request")
    public ResponseEntity<LabAnalysisDto> requestAnalysis(@RequestBody LabRequest request) {
        LabAnalysis saved = labUseCase.requestAnalysis(request.patientId, request.doctorId, request.typeAnalyse);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @PostMapping("/results/{id}")
    public ResponseEntity<LabAnalysisDto> submitResults(@PathVariable UUID id, @RequestBody LabResults results) {
        LabAnalysis updated = labUseCase.submitResults(id, results.resultat, results.unite, results.reference);
        return ResponseEntity.ok(toDto(updated));
    }

    private LabAnalysisDto toDto(LabAnalysis a) {
        LabAnalysisDto dto = new LabAnalysisDto();
        dto.id = a.getId();
        dto.patientId = a.getPatientId();
        dto.doctorId = a.getDoctorId();
        dto.typeAnalyse = a.getTypeAnalyse();
        if (a.getDateDemande() != null) dto.dateDemande = a.getDateDemande().atOffset(ZoneOffset.UTC).toString();
        if (a.getDateResultat() != null) dto.dateResultat = a.getDateResultat().atOffset(ZoneOffset.UTC).toString();
        dto.resultat = a.getResultat();
        dto.unite = a.getUnite();
        dto.valeursReference = a.getValeursReference();
        dto.statut = a.getStatut().name();
        return dto;
    }

    public static class LabAnalysisDto {
        public UUID id;
        public UUID patientId;
        public UUID doctorId;
        public String typeAnalyse;
        public String dateDemande;
        public String dateResultat;
        public String resultat;
        public String unite;
        public String valeursReference;
        public String statut;
    }

    public static class LabRequest {
        public UUID patientId;
        public UUID doctorId;
        public String typeAnalyse;
    }

    public static class LabResults {
        public String resultat;
        public String unite;
        public String reference;
    }
}
