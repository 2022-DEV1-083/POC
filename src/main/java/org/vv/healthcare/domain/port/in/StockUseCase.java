package org.vv.healthcare.domain.port.in;

import org.vv.healthcare.domain.model.StockItem;
import java.util.List;
import java.util.UUID;

public interface StockUseCase {
    StockItem addItem(StockItem item);
    List<StockItem> getStockStatus();
    StockItem updateQuantity(UUID id, Double quantite);
}
