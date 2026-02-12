package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Room;

import java.util.List;

public interface RoomPort {
    List<Room> findAll();
}
