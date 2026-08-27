package com.lumiere.api.pos;

import com.lumiere.api.catalog.Product;
import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.InsufficientStockException;
import com.lumiere.api.inventory.InventoryService;
import com.lumiere.api.inventory.MovementType;
import com.lumiere.api.order.InvalidStatusTransitionException;
import com.lumiere.api.pos.dto.CompleteSaleRequest;
import com.lumiere.api.pos.dto.HoldSaleRequest;
import com.lumiere.api.pos.dto.PosProductSummary;
import com.lumiere.api.pos.dto.ReceiptResponse;
import com.lumiere.api.pos.dto.RefundSaleRequest;
import com.lumiere.api.pos.dto.SaleItemRequest;
import com.lumiere.api.pos.dto.SaleItemResponse;
import com.lumiere.api.pos.dto.SalePaymentRequest;
import com.lumiere.api.pos.dto.SalePaymentResponse;
import com.lumiere.api.pos.dto.SaleResponse;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PosService {

    // Hardcoded for this phase — no store-settings table exists yet. Lives here rather than
    // in application.yml since it's receipt copy, not runtime configuration.
    static final String STORE_NAME = "LUMIÈRE Optical";
    static final String STORE_ADDRESS = "12 Rruga e Dritave, Tiranë, Albania";

    private final SaleRepository saleRepository;
    private final RefundRepository refundRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;

    @Transactional(readOnly = true)
    public List<PosProductSummary> searchProducts(String q, String barcode) {
        if (barcode != null && !barcode.isBlank()) {
            return productRepository.findByBarcodeAndActiveTrue(barcode.trim())
                    .map(this::toProductSummary)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return productRepository.findTop20ByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(q.trim()).stream()
                .map(this::toProductSummary)
                .toList();
    }

    @Transactional
    public SaleResponse holdSale(UUID cashierId, HoldSaleRequest request) {
        Sale sale = Sale.builder()
                .saleNumber(generateSaleNumber())
                .cashierId(cashierId)
                .customerId(request.customerId())
                .status(SaleStatus.HELD)
                .build();

        // No locking/stock decrement on hold — nothing is committed until completion, so a
        // held sale can't block stock another cashier needs right now.
        Totals totals = buildItems(sale, request.items(), false);
        sale.setSubtotal(totals.subtotal());
        sale.setDiscount(totals.discount());
        sale.setVatTotal(totals.vatTotal());
        sale.setTotal(totals.total());

        sale = saleRepository.save(sale);
        return toResponse(sale);
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> listHeld() {
        return saleRepository.findByStatusOrderByCreatedAtDesc(SaleStatus.HELD).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SaleResponse getHeldSale(UUID id) {
        Sale sale = getOrThrow(id);
        if (sale.getStatus() != SaleStatus.HELD) {
            throw new ResourceNotFoundException("Held sale not found.");
        }
        return toResponse(sale);
    }

    @Transactional
    public SaleResponse completeSale(UUID cashierId, CompleteSaleRequest request) {
        Sale sale;
        if (request.heldSaleId() != null) {
            sale = getOrThrow(request.heldSaleId());
            if (sale.getStatus() != SaleStatus.HELD) {
                throw new InvalidStatusTransitionException("This sale is not currently held.");
            }
            sale.clearItems();
        } else {
            sale = Sale.builder()
                    .saleNumber(generateSaleNumber())
                    .cashierId(cashierId)
                    .status(SaleStatus.HELD) // overwritten below once totals are set
                    .build();
        }
        sale.setCustomerId(request.customerId());

        // Locks each product row (in stable id order, same deadlock-avoidance pattern as
        // OrderService.checkout) and validates stock synchronously, before anything commits.
        Totals totals = buildItems(sale, request.items(), true);
        sale.setSubtotal(totals.subtotal());
        sale.setDiscount(totals.discount());
        sale.setVatTotal(totals.vatTotal());
        sale.setTotal(totals.total());

        BigDecimal totalPaid = request.payments().stream()
                .map(SalePaymentRequest::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalPaid.compareTo(totals.total()) < 0) {
            throw new InsufficientPaymentException(
                    "Payment total (" + totalPaid + ") is less than the sale total (" + totals.total() + ").");
        }

        sale.setStatus(SaleStatus.COMPLETED);
        for (SalePaymentRequest p : request.payments()) {
            sale.addPayment(SalePayment.builder().amount(p.amount()).method(p.method()).build());
        }
        sale = saleRepository.save(sale);

        for (SaleItem item : sale.getItems()) {
            inventoryService.adjustStock(
                    item.getProduct().getId(), -item.getQuantity(), MovementType.SALE,
                    "POS sale " + sale.getSaleNumber(), cashierId, "POS_SALE", sale.getId(), false);
        }

        return toResponse(sale);
    }

    @Transactional
    public SaleResponse voidSale(UUID saleId, UUID byUserId, String reason) {
        Sale sale = getOrThrow(saleId);
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new InvalidStatusTransitionException("Only completed sales can be voided.");
        }
        if (!sale.getCreatedAt().toLocalDate().equals(OffsetDateTime.now().toLocalDate())) {
            throw new InvalidStatusTransitionException("Sales can only be voided on the same day they were made.");
        }

        for (SaleItem item : sale.getItems()) {
            if (item.getProduct() != null) {
                inventoryService.adjustStock(
                        item.getProduct().getId(), item.getQuantity(), MovementType.CUSTOMER_RETURN,
                        "Void of POS sale " + sale.getSaleNumber() + (reason == null ? "" : " (" + reason + ")"),
                        byUserId, "POS_SALE", sale.getId(), false);
            }
        }

        sale.setStatus(SaleStatus.VOIDED);
        sale = saleRepository.save(sale);
        return toResponse(sale);
    }

    @Transactional
    public SaleResponse refund(UUID saleId, UUID byUserId, RefundSaleRequest request) {
        Sale sale = getOrThrow(saleId);
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new InvalidStatusTransitionException("Only completed sales can be refunded.");
        }

        List<SaleItem> targets = sale.getItems().stream()
                .filter(i -> request.saleItemIds().contains(i.getId()))
                .toList();
        if (targets.size() != request.saleItemIds().size()) {
            throw new ResourceNotFoundException("One or more sale items were not found on this sale.");
        }
        if (targets.stream().anyMatch(SaleItem::isRefunded)) {
            throw new InvalidStatusTransitionException("One or more selected items have already been refunded.");
        }

        BigDecimal refundAmount = BigDecimal.ZERO;
        for (SaleItem item : targets) {
            if (item.getProduct() != null) {
                inventoryService.adjustStock(
                        item.getProduct().getId(), item.getQuantity(), MovementType.CUSTOMER_RETURN,
                        "Refund on POS sale " + sale.getSaleNumber() + (request.reason() == null ? "" : " (" + request.reason() + ")"),
                        byUserId, "POS_SALE", sale.getId(), false);
                // Refund the gross amount actually paid for the line — line_total is net of
                // discount but doesn't carry its own VAT column, so VAT is recomputed here
                // from the product's current rate rather than stored redundantly on sale_items.
                BigDecimal itemVat = item.getLineTotal()
                        .multiply(item.getProduct().getVatRate())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                refundAmount = refundAmount.add(item.getLineTotal()).add(itemVat);
            } else {
                refundAmount = refundAmount.add(item.getLineTotal());
            }
            item.setRefunded(true);
        }

        Refund refund = Refund.builder()
                .saleId(sale.getId())
                .amount(refundAmount)
                .reason(request.reason())
                .byUserId(byUserId)
                .build();
        refundRepository.save(refund);

        boolean allRefunded = sale.getItems().stream().allMatch(SaleItem::isRefunded);
        if (allRefunded) {
            sale.setStatus(SaleStatus.REFUNDED);
        }
        sale = saleRepository.save(sale);
        return toResponse(sale);
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(UUID id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public ReceiptResponse getReceipt(UUID id) {
        Sale sale = getOrThrow(id);
        User cashier = userRepository.findById(sale.getCashierId()).orElse(null);
        User customer = sale.getCustomerId() == null ? null : userRepository.findById(sale.getCustomerId()).orElse(null);

        List<SaleItemResponse> items = sale.getItems().stream().map(this::toItemResponse).toList();
        List<SalePaymentResponse> payments = sale.getPayments().stream().map(this::toPaymentResponse).toList();
        BigDecimal totalPaid = payments.stream().map(SalePaymentResponse::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal changeDue = totalPaid.subtract(sale.getTotal()).max(BigDecimal.ZERO);

        return new ReceiptResponse(
                sale.getId(), sale.getSaleNumber(), STORE_NAME, STORE_ADDRESS,
                displayName(cashier), displayName(customer),
                items, sale.getSubtotal(), sale.getDiscount(), sale.getVatTotal(), sale.getTotal(),
                payments, totalPaid, changeDue, sale.getCreatedAt()
        );
    }

    // ---- internals ----

    private record Totals(BigDecimal subtotal, BigDecimal discount, BigDecimal vatTotal, BigDecimal total) {
    }

    /**
     * Populates {@code sale}'s item collection from the request and returns the computed
     * totals. When {@code lockAndValidateStock} is true (completing a sale), each product row
     * is locked in stable id order — same deadlock-avoidance pattern as OrderService.checkout —
     * and stock is verified synchronously so a failure here rolls back before anything commits.
     */
    private Totals buildItems(Sale sale, List<SaleItemRequest> requests, boolean lockAndValidateStock) {
        List<SaleItemRequest> sorted = requests.stream()
                .sorted(Comparator.comparing(SaleItemRequest::productId))
                .toList();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal vatTotal = BigDecimal.ZERO;

        for (SaleItemRequest req : sorted) {
            Product product = lockAndValidateStock
                    ? productRepository.findByIdForUpdate(req.productId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found."))
                    : productRepository.findById(req.productId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            if (!product.isActive()) {
                throw new InsufficientStockException(product.getName() + " is no longer available.");
            }
            if (lockAndValidateStock && product.getStockQuantity() < req.quantity()) {
                throw new InsufficientStockException(
                        "Only " + product.getStockQuantity() + " left of " + product.getName() + ".");
            }

            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal grossLine = unitPrice.multiply(BigDecimal.valueOf(req.quantity()));
            BigDecimal itemDiscount = req.discount() == null ? BigDecimal.ZERO : req.discount();
            BigDecimal lineTotal = grossLine.subtract(itemDiscount).max(BigDecimal.ZERO);
            BigDecimal lineVat = lineTotal.multiply(product.getVatRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            subtotal = subtotal.add(grossLine);
            discount = discount.add(itemDiscount);
            vatTotal = vatTotal.add(lineVat);

            sale.addItem(SaleItem.builder()
                    .product(product)
                    .productNameSnapshot(product.getName())
                    .unitPriceSnapshot(unitPrice)
                    .quantity(req.quantity())
                    .discount(itemDiscount)
                    .lineTotal(lineTotal)
                    .build());
        }

        BigDecimal total = subtotal.subtract(discount).add(vatTotal);
        return new Totals(subtotal, discount, vatTotal, total);
    }

    private String generateSaleNumber() {
        long seq = saleRepository.nextSaleNumberSequence();
        int year = OffsetDateTime.now().getYear();
        return String.format("POS-%d-%04d", year, seq);
    }

    private Sale getOrThrow(UUID id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found."));
    }

    private SaleResponse toResponse(Sale sale) {
        Map<UUID, User> users = resolveUsers(Arrays.asList(sale.getCashierId(), sale.getCustomerId()));
        User cashier = users.get(sale.getCashierId());
        User customer = sale.getCustomerId() == null ? null : users.get(sale.getCustomerId());

        List<SaleItemResponse> items = sale.getItems().stream().map(this::toItemResponse).toList();
        List<SalePaymentResponse> payments = sale.getPayments().stream().map(this::toPaymentResponse).toList();
        BigDecimal totalPaid = payments.stream().map(SalePaymentResponse::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal changeDue = totalPaid.subtract(sale.getTotal()).max(BigDecimal.ZERO);
        BigDecimal totalRefunded = refundRepository.findBySaleIdOrderByCreatedAtAsc(sale.getId()).stream()
                .map(Refund::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SaleResponse(
                sale.getId(), sale.getSaleNumber(), sale.getStatus().name(),
                sale.getCashierId(), displayName(cashier), sale.getCustomerId(), displayName(customer),
                sale.getSubtotal(), sale.getDiscount(), sale.getVatTotal(), sale.getTotal(),
                totalPaid, changeDue, totalRefunded,
                items, payments, sale.getCreatedAt()
        );
    }

    private SaleItemResponse toItemResponse(SaleItem item) {
        return new SaleItemResponse(
                item.getId(), item.getProduct() == null ? null : item.getProduct().getId(),
                item.getProductNameSnapshot(), item.getUnitPriceSnapshot(), item.getQuantity(),
                item.getDiscount(), item.getLineTotal(), item.isRefunded()
        );
    }

    private SalePaymentResponse toPaymentResponse(SalePayment payment) {
        return new SalePaymentResponse(payment.getId(), payment.getAmount(), payment.getMethod(), payment.getPaidAt());
    }

    private PosProductSummary toProductSummary(Product product) {
        String imageUrl = product.getImages().stream().findFirst()
                .map(img -> toAbsoluteUrl(img.getUrl())).orElse(null);
        return new PosProductSummary(
                product.getId(), product.getName(), product.getSku(), product.getBarcode(),
                product.getSellingPrice(), product.getVatRate(), product.getStockQuantity(), imageUrl
        );
    }

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }

    private Map<UUID, User> resolveUsers(List<UUID> ids) {
        List<UUID> distinct = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(distinct).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
    }

    private String displayName(User user) {
        if (user == null) {
            return null;
        }
        return (user.getFirstName() + " " + user.getLastName()).trim();
    }
}
