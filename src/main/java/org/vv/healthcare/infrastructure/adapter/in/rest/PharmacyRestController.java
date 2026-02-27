package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.Prescription;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.PharmacieApi;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.PrescriptionLignesInner;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PharmacyRestController implements PharmacieApi {

    @Override
    public ResponseEntity<List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Prescription>> pharmaciePrescriptionsGet(UUID patientId) {
        // Mock implementation
        return ResponseEntity.ok(List.of());
    }

    @Override
    public ResponseEntity<org.vv.healthcare.infrastructure.adapter.in.rest.model.Prescription> pharmaciePrescriptionsPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.Prescription prescriptionDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prescriptionDto);
    }
}
