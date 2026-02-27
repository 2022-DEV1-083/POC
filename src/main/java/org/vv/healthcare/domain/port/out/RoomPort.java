package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Room;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomPort {
    Room save(Room room);
    List<Room> findAll();
    List<Room> findByType(Room.Type type);
    Optional<Room> findById(UUID id);
}
