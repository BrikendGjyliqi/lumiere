package com.lumiere.api.inventory;

import java.util.UUID;

// Projection for the movement-sum reconciliation check: for each product, the sum of all
// its stock_movements.quantity_change, which should always equal products.stock_quantity.
public interface ProductStockTotal {
    UUID getProductId();

    Long getTotal();
}
