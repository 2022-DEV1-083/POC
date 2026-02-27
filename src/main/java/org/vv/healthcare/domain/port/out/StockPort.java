package org.vv.healthcare.domain.port.out;

import org.vv.healthcare.domain.model.StockItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockPort {
    StockItem save(StockItem item);
    List<StockItem> findAll();
    Optional<StockItem> findById(UUID id);
}
