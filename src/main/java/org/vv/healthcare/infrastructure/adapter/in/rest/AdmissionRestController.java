package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.vv.healthcare.domain.model.Admission;
import org.vv.healthcare.domain.model.Room;
import org.vv.healthcare.domain.port.in.AdmissionUseCase;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.AdmissionsApi;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.RessourcesApi;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.*;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AdmissionRestController implements AdmissionsApi, RessourcesApi {

    private final AdmissionUseCase admissionUseCase;

    @Override
    public java.util.Optional<org.springframework.web.context.request.NativeWebRequest> getRequest() {
        return java.util.Optional.empty();
    }

    // Implementation of AdmissionsApi
    @Override
    public ResponseEntity<PageAdmission> admissionsGet(Integer page, Integer size) {
        List<Admission> domainAdmissions = admissionUseCase.getActiveAdmissions();
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Admission> restAdmissions = domainAdmissions.stream()
                .map(this::toRestAdmission)
                .collect(Collectors.toList());

        PageAdmission pageDto = new PageAdmission();
        pageDto.setContent(restAdmissions);
        pageDto.setPage(page != null ? page : 0);
        pageDto.setSize(size != null ? size : restAdmissions.size());
        pageDto.setTotalElements((long) restAdmissions.size());
        pageDto.setTotalPages(1);

        return ResponseEntity.ok(pageDto);
    }

    @Override
    public ResponseEntity<Void> admissionsPost(AdmissionInput admissionInput) {
        admissionUseCase.admitPatient(admissionInput.getPatientId(), admissionInput.getRoomId(), admissionInput.getMotif());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Implementation of RessourcesApi (Doctors & Rooms)
    @Override
    public ResponseEntity<PageDoctor> doctorsGet(SpecialiteMedicale specialite, Integer page, Integer size) {
        PageDoctor pageDto = new PageDoctor();
        pageDto.setPage(page != null ? page : 0);
        pageDto.setSize(size != null ? size : 20);
        return ResponseEntity.ok(pageDto);
    }

    @Override
    public ResponseEntity<PageRoom> roomsGet(Integer page, Integer size) {
        List<Room> domainRooms = admissionUseCase.getAllRooms();
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Room> restRooms = domainRooms.stream()
                .map(this::toRestRoom)
                .collect(Collectors.toList());

        PageRoom pageDto = new PageRoom();
        pageDto.setContent(restRooms);
        pageDto.setPage(page != null ? page : 0);
        pageDto.setSize(size != null ? size : restRooms.size());
        pageDto.setTotalElements((long) restRooms.size());
        pageDto.setTotalPages(1);

        return ResponseEntity.ok(pageDto);
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.Admission toRestAdmission(Admission a) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.Admission rest = new org.vv.healthcare.infrastructure.adapter.in.rest.model.Admission();
        rest.setId(a.getId());
        rest.setPatientId(a.getPatientId());
        rest.setRoomId(a.getRoomId());
        if (a.getDateEntree() != null) rest.setDateEntree(a.getDateEntree().atOffset(ZoneOffset.UTC));
        if (a.getDateSortiePrevue() != null) rest.setDateSortiePrevue(a.getDateSortiePrevue().atOffset(ZoneOffset.UTC));
        rest.setMotif(a.getMotif());
        if (a.getStatut() != null) rest.setStatut(org.vv.healthcare.infrastructure.adapter.in.rest.model.Admission.StatutEnum.fromValue(a.getStatut().name()));
        return rest;
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.Room toRestRoom(Room r) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.Room rest = new org.vv.healthcare.infrastructure.adapter.in.rest.model.Room();
        rest.setId(r.getId());
        rest.setNumero(r.getNumero());
        if (r.getType() != null) rest.setType(org.vv.healthcare.infrastructure.adapter.in.rest.model.Room.TypeEnum.fromValue(r.getType().name()));
        rest.setOccupee(r.isOccupee());
        rest.setCapacite(r.getCapacite());
        return rest;
    }
}
