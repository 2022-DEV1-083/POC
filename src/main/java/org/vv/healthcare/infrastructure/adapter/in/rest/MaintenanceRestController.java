package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.MaintenanceApi;
import org.vv.healthcare.infrastructure.adapter.in.rest.model.MaintenanceTask;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MaintenanceRestController implements MaintenanceApi {

    @Override
    public ResponseEntity<List<MaintenanceTask>> maintenanceTachesGet() {
        return ResponseEntity.ok(List.of());
    }

    @Override
    public ResponseEntity<Void> maintenanceTachesPost(MaintenanceTask maintenanceTask) {
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
