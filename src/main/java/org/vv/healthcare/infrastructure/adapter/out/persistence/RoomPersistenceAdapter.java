package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.Room;
import org.vv.healthcare.domain.port.out.RoomPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.RoomEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.RoomJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class RoomPersistenceAdapter implements RoomPort {

    private final RoomJpaRepository repository;

    @Override
    public Room save(Room room) {
        RoomEntity entity = toEntity(room);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Room> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Room> findByType(Room.Type type) {
        return repository.findByType(type.name()).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Room> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private RoomEntity toEntity(Room r) {
        return RoomEntity.builder()
                .id(r.getId())
                .numero(r.getNumero())
                .type(r.getType() != null ? r.getType().name() : null)
                .occupee(r.isOccupee())
                .capacite(r.getCapacite())
                .build();
    }

    private Room toDomain(RoomEntity e) {
        return Room.builder()
                .id(e.getId())
                .numero(e.getNumero())
                .type(e.getType() != null ? Room.Type.valueOf(e.getType()) : null)
                .occupee(e.isOccupee())
                .capacite(e.getCapacite())
                .build();
    }
}
