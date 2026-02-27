package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.TarificationEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.TarificationJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tarification")
@RequiredArgsConstructor
public class TarificationRestController {

    private final TarificationJpaRepository repository;

    @GetMapping("/actes")
    public ResponseEntity<List<TarificationEntity>> getActes() {
        return ResponseEntity.ok(repository.findAll());
    }
}
