package com.lumiere.api.inventory;

import com.lumiere.api.catalog.Product;
import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.dto.InventoryProductSummary;
import com.lumiere.api.inventory.dto.InventorySummaryResponse;
import com.lumiere.api.inventory.dto.StockAdjustRequest;
import com.lumiere.api.inventory.dto.StockAdjustResponse;
import com.lumiere.api.inventory.dto.StockMovementResponse;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;

    @Transactional
    public StockAdjustResponse adjustStock(
            UUID productId, int quantityChange, MovementType type, String reason,
            UUID performedByUserId, String referenceType, UUID referenceId, boolean allowNegative
    ) {
        // Pessimistic lock: holds the row for the rest of this transaction so a second,
        // concurrent adjustment on the same product blocks until this one commits.
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        int newQuantity = product.getStockQuantity() + quantityChange;
        boolean manualOverride = type == MovementType.MANUAL_ADJUSTMENT && allowNegative;
        if (newQuantity < 0 && !manualOverride) {
            throw new InsufficientStockException(
                    "Adjustment would take stock to " + newQuantity + " (currently " + product.getStockQuantity() + ").");
        }

        product.setStockQuantity(newQuantity);
        productRepository.save(product);

        StockMovement movement = StockMovement.builder()
                .product(product)
                .quantityChange(quantityChange)
                .type(type)
                .reason(reason)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .performedBy(performedByUserId)
                .build();
        movement = stockMovementRepository.save(movement);

        return new StockAdjustResponse(product.getId(), product.getStockQuantity(), toResponse(movement));
    }

    @Transactional
    public StockAdjustResponse adjustStock(StockAdjustRequest request, UUID performedByUserId) {
        return adjustStock(
                request.productId(),
                request.quantityChange(),
                request.type(),
                request.reason(),
                performedByUserId,
                null,
                null,
                request.allowNegative() != null && request.allowNegative()
        );
    }

    @Transactional
    public StockAdjustResponse recordInitialPurchase(UUID productId, int quantity, UUID performedByUserId) {
        return adjustStock(productId, quantity, MovementType.PURCHASE, "Initial stock", performedByUserId, null, null, false);
    }

    @Transactional(readOnly = true)
    public PagedResponse<StockMovementResponse> getMovementHistory(UUID productId, int page, int size) {
        Page<StockMovement> result = stockMovementRepository.findByProductIdOrderByCreatedAtDesc(
                productId, PageRequest.of(page, size));
        return toPagedResponse(result);
    }

    @Transactional(readOnly = true)
    public PagedResponse<StockMovementResponse> searchMovements(UUID productId, MovementType type, int page, int size) {
        Specification<StockMovement> spec = Specification.where(null);
        if (productId != null) {
            spec = spec.and(StockMovementSpecifications.productId(productId));
        }
        if (type != null) {
            spec = spec.and(StockMovementSpecifications.type(type));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<StockMovement> result = stockMovementRepository.findAll(spec, pageable);
        return toPagedResponse(result);
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse getSummary() {
        long total = productRepository.countActive();
        long outOfStock = productRepository.countOutOfStock();
        long lowStock = productRepository.countLowStockExcludingOutOfStock();
        long inStock = total - outOfStock - lowStock;
        BigDecimal inventoryValue = productRepository.sumInventoryValue();
        return new InventorySummaryResponse(total, inStock, lowStock, outOfStock, inventoryValue);
    }

    @Transactional(readOnly = true)
    public List<InventoryProductSummary> getLowStockProducts() {
        return productRepository.findLowStock().stream().map(this::toProductSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryProductSummary> getOutOfStockProducts() {
        return productRepository.findOutOfStock().stream().map(this::toProductSummary).toList();
    }

    private PagedResponse<StockMovementResponse> toPagedResponse(Page<StockMovement> page) {
        Map<UUID, User> users = resolveUsers(page.getContent());
        List<StockMovementResponse> items = page.getContent().stream()
                .map(m -> toResponse(m, users.get(m.getPerformedBy())))
                .toList();
        return new PagedResponse<>(items, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private Map<UUID, User> resolveUsers(List<StockMovement> movements) {
        List<UUID> userIds = movements.stream()
                .map(StockMovement::getPerformedBy)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
    }

    private StockMovementResponse toResponse(StockMovement movement) {
        User user = movement.getPerformedBy() == null ? null : userRepository.findById(movement.getPerformedBy()).orElse(null);
        return toResponse(movement, user);
    }

    private StockMovementResponse toResponse(StockMovement movement, User performedByUser) {
        Product product = movement.getProduct();
        return new StockMovementResponse(
                movement.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                movement.getQuantityChange(),
                movement.getType().name(),
                movement.getReason(),
                movement.getReferenceType(),
                movement.getReferenceId(),
                movement.getPerformedBy(),
                performedByUser == null ? null : performedByUser.getEmail(),
                movement.getCreatedAt()
        );
    }

    private InventoryProductSummary toProductSummary(Product product) {
        String imageUrl = product.getImages().stream().findFirst()
                .map(img -> toAbsoluteUrl(img.getUrl())).orElse(null);
        return new InventoryProductSummary(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getStockQuantity(),
                product.getMinStock(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                imageUrl
        );
    }

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }
}
