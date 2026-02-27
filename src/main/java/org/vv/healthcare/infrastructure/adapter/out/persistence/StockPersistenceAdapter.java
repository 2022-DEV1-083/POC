package org.vv.healthcare.infrastructure.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.vv.healthcare.domain.model.StockItem;
import org.vv.healthcare.domain.port.out.StockPort;
import org.vv.healthcare.infrastructure.adapter.out.persistence.entity.StockItemEntity;
import org.vv.healthcare.infrastructure.adapter.out.persistence.repository.StockItemJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Primary
@Component
@RequiredArgsConstructor
public class StockPersistenceAdapter implements StockPort {

    private final StockItemJpaRepository repository;

    @Override
    public StockItem save(StockItem item) {
        StockItemEntity entity = toEntity(item);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public List<StockItem> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<StockItem> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private StockItemEntity toEntity(StockItem i) {
        return StockItemEntity.builder()
                .id(i.getId())
                .code(i.getCode())
                .nom(i.getNom())
                .categorie(i.getCategorie() != null ? i.getCategorie().name() : null)
                .quantite(i.getQuantite())
                .seuilAlerte(i.getSeuilAlerte())
                .emplacement(i.getEmplacement())
                .build();
    }

    private StockItem toDomain(StockItemEntity e) {
        return StockItem.builder()
                .id(e.getId())
                .code(e.getCode())
                .nom(e.getNom())
                .categorie(e.getCategorie() != null ? StockItem.Category.valueOf(e.getCategorie()) : null)
                .quantite(e.getQuantite())
                .seuilAlerte(e.getSeuilAlerte())
                .emplacement(e.getEmplacement())
                .build();
    }
}
