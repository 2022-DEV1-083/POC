package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.Personnel;
import org.vv.healthcare.domain.port.in.StaffUseCase;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.PersonnelApi;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StaffRestController implements PersonnelApi {

    private final StaffUseCase staffUseCase;

    @Override
    public ResponseEntity<List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel>> personnelGet(String role) {
        List<Personnel> domainStaff;
        if (role != null) {
            try {
                domainStaff = staffUseCase.getStaffByRole(Personnel.Role.valueOf(role.toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            domainStaff = staffUseCase.getAllStaff();
        }
        
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel> restStaff = domainStaff.stream()
                .map(this::toRestModel)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(restStaff);
    }

    @Override
    public ResponseEntity<Void> personnelPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel personnelDto) {
        staffUseCase.registerStaff(toDomain(personnelDto));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel toRestModel(Personnel p) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel rest = new org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel();
        rest.setId(p.getId());
        rest.setCode(p.getCode());
        rest.setNom(p.getNom());
        rest.setPrenom(p.getPrenom());
        if (p.getRole() != null) {
            rest.setRole(org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel.RoleEnum.fromValue(p.getRole().name()));
        }
        rest.setDepartement(p.getDepartement());
        return rest;
    }

    private Personnel toDomain(org.vv.healthcare.infrastructure.adapter.in.rest.model.Personnel dto) {
        return Personnel.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .role(dto.getRole() != null ? Personnel.Role.valueOf(dto.getRole().getValue()) : null)
                .departement(dto.getDepartement())
                .build();
    }
}
