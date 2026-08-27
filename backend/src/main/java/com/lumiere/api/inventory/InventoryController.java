package com.lumiere.api.inventory;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.inventory.dto.InventoryProductSummary;
import com.lumiere.api.inventory.dto.InventorySummaryResponse;
import com.lumiere.api.inventory.dto.StockAdjustRequest;
import com.lumiere.api.inventory.dto.StockAdjustResponse;
import com.lumiere.api.inventory.dto.StockMovementResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final InventoryService inventoryService;

    @GetMapping("/summary")
    public InventorySummaryResponse summary() {
        return inventoryService.getSummary();
    }

    @GetMapping("/low-stock")
    public List<InventoryProductSummary> lowStock() {
        return inventoryService.getLowStockProducts();
    }

    @GetMapping("/out-of-stock")
    public List<InventoryProductSummary> outOfStock() {
        return inventoryService.getOutOfStockProducts();
    }

    @GetMapping("/movements")
    public PagedResponse<StockMovementResponse> movements(
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        return inventoryService.searchMovements(productId, parseType(type), page, size);
    }

    @PostMapping("/adjust")
    public StockAdjustResponse adjust(
            @Valid @RequestBody StockAdjustRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return inventoryService.adjustStock(request, principal.id());
    }

    @GetMapping("/products/{id}/movements")
    public PagedResponse<StockMovementResponse> productMovements(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size
    ) {
        return inventoryService.getMovementHistory(id, page, size);
    }

    private MovementType parseType(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return MovementType.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
