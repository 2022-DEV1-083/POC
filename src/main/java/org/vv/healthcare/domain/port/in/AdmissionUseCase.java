package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.Admission;
import org.vv.healthcare.domain.model.Room;
import java.util.List;
import java.util.UUID;

public interface AdmissionUseCase {
    Admission admitPatient(UUID patientId, UUID roomId, String motif);
    Admission dischargePatient(UUID admissionId);
    List<Admission> getActiveAdmissions();
    List<Room> getAllRooms();
    Room createRoom(Room room);
}
