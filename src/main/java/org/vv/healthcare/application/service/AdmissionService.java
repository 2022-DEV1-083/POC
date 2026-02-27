package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.Admission;
import org.vv.healthcare.domain.model.Room;
import org.vv.healthcare.domain.port.in.AdmissionUseCase;
import org.vv.healthcare.domain.port.out.AdmissionPort;
import org.vv.healthcare.domain.port.out.RoomPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdmissionService implements AdmissionUseCase {

    private final AdmissionPort admissionPort;
    private final RoomPort roomPort;

    @Override
    public Admission admitPatient(UUID patientId, UUID roomId, String motif) {
        Room room = roomPort.findById(roomId).orElseThrow(() -> new RuntimeException("Chambre non trouvée"));
        if (room.isOccupee()) {
            throw new RuntimeException("La chambre est déjà occupée");
        }

        Admission admission = Admission.builder()
                .patientId(patientId)
                .roomId(roomId)
                .motif(motif)
                .dateEntree(LocalDateTime.now())
                .statut(Admission.Statut.EN_COURS)
                .build();

        room.setOccupee(true);
        roomPort.save(room);
        
        return admissionPort.save(admission);
    }

    @Override
    public Admission dischargePatient(UUID admissionId) {
        Admission admission = admissionPort.findById(admissionId).orElseThrow(() -> new RuntimeException("Admission non trouvée"));
        admission.setStatut(Admission.Statut.TERMINE);
        admission.setDateSortiePrevue(LocalDateTime.now());

        Room room = roomPort.findById(admission.getRoomId()).orElseThrow(() -> new RuntimeException("Chambre non trouvée"));
        room.setOccupee(false);
        roomPort.save(room);

        return admissionPort.save(admission);
    }

    @Override
    public List<Admission> getActiveAdmissions() {
        return admissionPort.findByStatut(Admission.Statut.EN_COURS);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomPort.findAll();
    }

    @Override
    public Room createRoom(Room room) {
        return roomPort.save(room);
    }
}
