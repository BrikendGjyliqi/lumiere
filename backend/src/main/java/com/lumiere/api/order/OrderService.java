package com.lumiere.api.order;

import com.lumiere.api.address.AddressService;
import com.lumiere.api.cart.CartItem;
import com.lumiere.api.cart.CartService;
import com.lumiere.api.catalog.Product;
import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.InsufficientStockException;
import com.lumiere.api.inventory.InventoryService;
import com.lumiere.api.inventory.MovementType;
import com.lumiere.api.order.dto.AddPaymentRequest;
import com.lumiere.api.order.dto.CheckoutRequest;
import com.lumiere.api.order.dto.OrderItemResponse;
import com.lumiere.api.order.dto.OrderListItem;
import com.lumiere.api.order.dto.OrderResponse;
import com.lumiere.api.order.dto.OrderStatusHistoryResponse;
import com.lumiere.api.order.dto.PaymentResponse;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import com.lumiere.api.catalog.dto.PagedResponse;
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
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED),
            OrderStatus.PROCESSING, Set.of(OrderStatus.READY),
            OrderStatus.READY, Set.of(OrderStatus.COMPLETED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final AddressService addressService;
    private final InventoryService inventoryService;

    @Transactional
    public OrderResponse checkout(UUID userId, CheckoutRequest request) {
        // Confirms the address exists and belongs to this user (404s otherwise).
        addressService.getOwnedOrThrow(userId, request.shippingAddressId());

        List<CartItem> cartItems = cartService.getCartItemEntities(userId);
        if (cartItems.isEmpty()) {
            throw new EmptyCartException("Your cart is empty.");
        }

        // Lock rows in a stable (product id) order across all checkouts so two concurrent
        // carts sharing products can never deadlock waiting on each other's locks.
        List<CartItem> sortedItems = cartItems.stream()
                .sorted(Comparator.comparing(ci -> ci.getProduct().getId()))
                .toList();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal vatTotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        List<UUID> lockedProductIds = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();

        for (CartItem cartItem : sortedItems) {
            // Never trust client-supplied prices/availability — reload and lock straight
            // from the database for every item, inside this transaction.
            Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            if (!product.isActive()) {
                throw new InsufficientStockException(product.getName() + " is no longer available.");
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Only " + product.getStockQuantity() + " left of " + product.getName() + ".");
            }

            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineVat = lineTotal.multiply(product.getVatRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            subtotal = subtotal.add(lineTotal);
            vatTotal = vatTotal.add(lineVat);

            orderItems.add(OrderItem.builder()
                    .product(product)
                    .productNameSnapshot(product.getName())
                    .unitPriceSnapshot(unitPrice)
                    .quantity(cartItem.getQuantity())
                    .lineTotal(lineTotal)
                    .build());

            lockedProductIds.add(product.getId());
            quantities.add(cartItem.getQuantity());
        }

        BigDecimal shippingFee = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal total = subtotal.add(vatTotal).add(shippingFee).subtract(discount);

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .userId(userId)
                .status(OrderStatus.PENDING)
                .subtotal(subtotal)
                .discount(discount)
                .vatTotal(vatTotal)
                .shippingFee(shippingFee)
                .total(total)
                .shippingAddressId(request.shippingAddressId())
                .notes(request.notes())
                .build();

        for (OrderItem item : orderItems) {
            order.addItem(item);
        }
        order.addStatusHistory(OrderStatusHistory.builder()
                .status(OrderStatus.PENDING)
                .changedBy(userId)
                .note("Order placed")
                .build());

        order = orderRepository.save(order);

        for (int i = 0; i < lockedProductIds.size(); i++) {
            inventoryService.adjustStock(
                    lockedProductIds.get(i), -quantities.get(i), MovementType.SALE,
                    "Order " + order.getOrderNumber(), userId, "ORDER", order.getId(), false);
        }

        cartService.clearCart(userId);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderListItem> listMyOrders(UUID userId, int page, int size) {
        Page<Order> result = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        return toPagedListItems(result);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(UUID userId, UUID orderId, boolean isAdmin) {
        Order order = isAdmin
                ? orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("Order not found."))
                : orderRepository.findByIdAndUserId(orderId, userId).orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderListItem> listAllOrders(String status, String q, int page, int size) {
        Specification<Order> spec = Specification.where(null);
        if (status != null && !status.isBlank()) {
            try {
                spec = spec.and(OrderSpecifications.status(OrderStatus.valueOf(status.toUpperCase())));
            } catch (IllegalArgumentException ignored) {
                // unrecognized status filter — ignore rather than 400, matches other list endpoints
            }
        }
        if (q != null && !q.isBlank()) {
            List<UUID> matchingUserIds = userRepository.findByEmailContainingIgnoreCase(q).stream()
                    .map(User::getId)
                    .toList();
            Specification<Order> qSpec = OrderSpecifications.orderNumberContains(q);
            if (!matchingUserIds.isEmpty()) {
                qSpec = qSpec.or(OrderSpecifications.userIdIn(matchingUserIds));
            }
            spec = spec.and(qSpec);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> result = orderRepository.findAll(spec, pageable);
        return toPagedListItems(result);
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, OrderStatus newStatus, UUID adminUserId, String note) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        Set<OrderStatus> allowed = VALID_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move an order from " + order.getStatus() + " to " + newStatus + ".");
        }

        order.setStatus(newStatus);
        order.addStatusHistory(OrderStatusHistory.builder()
                .status(newStatus)
                .changedBy(adminUserId)
                .note(note)
                .build());
        order = orderRepository.save(order);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse addPayment(UUID orderId, AddPaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        Payment payment = Payment.builder()
                .order(order)
                .amount(request.amount())
                .method(request.method())
                .notes(request.notes())
                .build();
        paymentRepository.save(payment);

        return toResponse(order);
    }

    private String generateOrderNumber() {
        long seq = orderRepository.nextOrderNumberSequence();
        int year = OffsetDateTime.now().getYear();
        return String.format("ORD-%d-%04d", year, seq);
    }

    private PagedResponse<OrderListItem> toPagedListItems(Page<Order> page) {
        Map<UUID, User> users = resolveUsers(page.getContent().stream().map(Order::getUserId).toList());
        List<OrderListItem> items = page.getContent().stream()
                .map(order -> toListItem(order, users.get(order.getUserId())))
                .toList();
        return new PagedResponse<>(items, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private OrderListItem toListItem(Order order, User user) {
        return new OrderListItem(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus().name(),
                displayName(user),
                user == null ? null : user.getEmail(),
                order.getTotal(),
                paymentRepository.sumPaidForOrder(order.getId()),
                order.getCreatedAt()
        );
    }

    private OrderResponse toResponse(Order order) {
        User user = userRepository.findById(order.getUserId()).orElse(null);
        Map<UUID, User> statusUsers = resolveUsers(
                order.getStatusHistory().stream().map(OrderStatusHistory::getChangedBy).toList());

        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct() == null ? null : item.getProduct().getId(),
                        item.getProductNameSnapshot(),
                        item.getUnitPriceSnapshot(),
                        item.getQuantity(),
                        item.getLineTotal(),
                        item.getProduct() == null ? null : item.getProduct().getImages().stream()
                                .findFirst()
                                .map(img -> toAbsoluteUrl(img.getUrl()))
                                .orElse(null)
                ))
                .toList();

        List<OrderStatusHistoryResponse> history = order.getStatusHistory().stream()
                .map(h -> new OrderStatusHistoryResponse(
                        h.getStatus() == null ? null : h.getStatus().name(),
                        h.getChangedBy(),
                        statusUsers.get(h.getChangedBy()) == null ? null : statusUsers.get(h.getChangedBy()).getEmail(),
                        h.getChangedAt(),
                        h.getNote()
                ))
                .toList();

        List<Payment> payments = paymentRepository.findByOrderIdOrderByPaidAtAsc(order.getId());
        List<PaymentResponse> paymentResponses = payments.stream()
                .map(p -> new PaymentResponse(p.getId(), p.getAmount(), p.getMethod(), p.getPaidAt(), p.getNotes()))
                .toList();
        BigDecimal totalPaid = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = order.getTotal().subtract(totalPaid);

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus().name(),
                order.getUserId(),
                displayName(user),
                user == null ? null : user.getEmail(),
                order.getSubtotal(),
                order.getDiscount(),
                order.getVatTotal(),
                order.getShippingFee(),
                order.getTotal(),
                order.getShippingAddressId(),
                order.getShippingAddressId() == null ? null : addressService.findByIdForDisplay(order.getShippingAddressId()),
                order.getNotes(),
                items,
                history,
                paymentResponses,
                totalPaid,
                remaining,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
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

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }
}
