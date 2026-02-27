package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.Personnel;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonnelPort {
    Personnel save(Personnel personnel);
    List<Personnel> findAll();
    List<Personnel> findByRole(Personnel.Role role);
    Optional<Personnel> findById(UUID id);
}
