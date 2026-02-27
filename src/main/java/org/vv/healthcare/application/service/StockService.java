package org.vv.healthcare.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.vv.healthcare.domain.model.StockItem;
import org.vv.healthcare.domain.port.in.StockUseCase;
import org.vv.healthcare.domain.port.out.StockPort;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockService implements StockUseCase {

    private final StockPort stockPort;

    @Override
    public StockItem addItem(StockItem item) {
        return stockPort.save(item);
    }

    @Override
    public List<StockItem> getStockStatus() {
        return stockPort.findAll();
    }

    @Override
    public StockItem updateQuantity(UUID id, Double quantite) {
        StockItem item = stockPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        item.setQuantite(quantite);
        return stockPort.save(item);
    }
}
