package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Personnel;
import org.vv.healthcare.domain.port.out.PersonnelPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.PersonnelEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.PersonnelJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class PersonnelPersistenceAdapter implements PersonnelPort {

    private final PersonnelJpaRepository repository;

    @Override
    public Personnel save(Personnel personnel) {
        PersonnelEntity entity = toEntity(personnel);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Personnel> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Personnel> findByRole(Personnel.Role role) {
        return repository.findByRole(role.name()).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Personnel> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private PersonnelEntity toEntity(Personnel p) {
        return PersonnelEntity.builder()
                .id(p.getId())
                .code(p.getCode())
                .nom(p.getNom())
                .prenom(p.getPrenom())
                .role(p.getRole() != null ? p.getRole().name() : null)
                .departement(p.getDepartement())
                .build();
    }

    private Personnel toDomain(PersonnelEntity e) {
        return Personnel.builder()
                .id(e.getId())
                .code(e.getCode())
                .nom(e.getNom())
                .prenom(e.getPrenom())
                .role(e.getRole() != null ? Personnel.Role.valueOf(e.getRole()) : null)
                .departement(e.getDepartement())
                .build();
    }
}
