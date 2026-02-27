package org.vv.healthcare.infrastructure.adapter.in.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vv.healthcare.domain.model.StockItem;
import org.vv.healthcare.domain.port.in.StockUseCase;
import org.vv.healthcare.infrastructure.adapter.in.rest.api.StockApi;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StockRestController implements StockApi {

    private final StockUseCase stockUseCase;

    @Override
    public ResponseEntity<List<org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem>> stockGet() {
        List<org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem> restItems = stockUseCase.getStockStatus().stream()
                .map(this::toRestModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(restItems);
    }

    @Override
    public ResponseEntity<Void> stockPost(org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem stockItem) {
        stockUseCase.addItem(toDomain(stockItem));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem toRestModel(StockItem item) {
        org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem rest = new org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem();
        rest.setId(item.getId());
        rest.setCode(item.getCode());
        rest.setNom(item.getNom());
        if (item.getCategorie() != null) {
            rest.setCategorie(org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem.CategorieEnum.fromValue(item.getCategorie().name()));
        }
        rest.setQuantite(item.getQuantite());
        rest.setSeuilAlerte(item.getSeuilAlerte());
        rest.setEmplacement(item.getEmplacement());
        return rest;
    }

    private StockItem toDomain(org.vv.healthcare.infrastructure.adapter.in.rest.model.StockItem dto) {
        return StockItem.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .nom(dto.getNom())
                .categorie(dto.getCategorie() != null ? StockItem.Category.valueOf(dto.getCategorie().getValue()) : null)
                .quantite(dto.getQuantite())
                .seuilAlerte(dto.getSeuilAlerte())
                .emplacement(dto.getEmplacement())
                .build();
    }
}
