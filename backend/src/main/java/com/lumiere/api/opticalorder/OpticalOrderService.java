package com.lumiere.api.opticalorder;

import com.lumiere.api.catalog.Product;
import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.InventoryService;
import com.lumiere.api.inventory.MovementType;
import com.lumiere.api.lens.Lens;
import com.lumiere.api.lens.LensCoating;
import com.lumiere.api.lens.LensCoatingRepository;
import com.lumiere.api.lens.LensRepository;
import com.lumiere.api.lens.dto.LensCoatingResponse;
import com.lumiere.api.lens.dto.LensImageSummary;
import com.lumiere.api.lens.dto.LensResponse;
import com.lumiere.api.opticalorder.dto.CreateOpticalOrderRequest;
import com.lumiere.api.opticalorder.dto.FrameSummary;
import com.lumiere.api.opticalorder.dto.OpticalOrderListItem;
import com.lumiere.api.opticalorder.dto.OpticalOrderResponse;
import com.lumiere.api.opticalorder.dto.OpticalOrderStatusHistoryResponse;
import com.lumiere.api.order.InvalidStatusTransitionException;
import com.lumiere.api.order.Payment;
import com.lumiere.api.order.PaymentRepository;
import com.lumiere.api.order.dto.AddPaymentRequest;
import com.lumiere.api.order.dto.PaymentResponse;
import com.lumiere.api.prescription.PrescriptionService;
import com.lumiere.api.prescription.dto.PrescriptionResponse;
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
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OpticalOrderService {

    private static final Map<OpticalOrderStatus, Set<OpticalOrderStatus>> VALID_TRANSITIONS = Map.of(
            OpticalOrderStatus.PENDING, Set.of(OpticalOrderStatus.ORDERED, OpticalOrderStatus.CANCELLED),
            OpticalOrderStatus.ORDERED, Set.of(OpticalOrderStatus.IN_PRODUCTION, OpticalOrderStatus.CANCELLED),
            OpticalOrderStatus.IN_PRODUCTION, Set.of(OpticalOrderStatus.READY, OpticalOrderStatus.CANCELLED),
            OpticalOrderStatus.READY, Set.of(OpticalOrderStatus.COLLECTED),
            OpticalOrderStatus.COLLECTED, Set.of(),
            OpticalOrderStatus.CANCELLED, Set.of()
    );

    private final OpticalOrderRepository opticalOrderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final LensRepository lensRepository;
    private final LensCoatingRepository lensCoatingRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final PrescriptionService prescriptionService;

    @Transactional
    public OpticalOrderResponse create(CreateOpticalOrderRequest request, UUID performedByUserId) {
        if (!userRepository.existsById(request.customerId())) {
            throw new ResourceNotFoundException("Customer not found.");
        }
        Product frame = productRepository.findById(request.frameProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Frame not found."));
        Lens rightLens = lensRepository.findById(request.rightLensId())
                .orElseThrow(() -> new ResourceNotFoundException("Right lens not found."));
        Lens leftLens = lensRepository.findById(request.leftLensId())
                .orElseThrow(() -> new ResourceNotFoundException("Left lens not found."));
        if (request.prescriptionId() != null && prescriptionService.getById(request.prescriptionId()).isEmpty()) {
            throw new ResourceNotFoundException("Prescription not found.");
        }

        List<UUID> coatingIds = request.coatingIds() == null ? List.of() : request.coatingIds();
        List<LensCoating> coatings = lensCoatingRepository.findAllById(coatingIds);
        if (coatings.size() != coatingIds.size()) {
            throw new ResourceNotFoundException("One or more coatings not found.");
        }

        BigDecimal total = frame.getSellingPrice()
                .add(rightLens.getSellingPrice())
                .add(leftLens.getSellingPrice());
        for (LensCoating coating : coatings) {
            total = total.add(coating.getExtraPrice());
        }

        BigDecimal deposit = request.depositPaid() == null ? BigDecimal.ZERO : request.depositPaid();

        OpticalOrder order = OpticalOrder.builder()
                .orderNumber(generateOrderNumber())
                .customerId(request.customerId())
                .frameProductId(frame.getId())
                .prescriptionId(request.prescriptionId())
                .rightLensId(rightLens.getId())
                .leftLensId(leftLens.getId())
                .status(OpticalOrderStatus.PENDING)
                .total(total)
                .depositPaid(deposit)
                .notes(request.notes())
                .build();
        order.getCoatings().addAll(coatings);
        order.addStatusHistory(OpticalOrderStatusHistory.builder()
                .status(OpticalOrderStatus.PENDING)
                .changedBy(performedByUserId)
                .note("Optical order created")
                .build());

        order = opticalOrderRepository.save(order);

        inventoryService.adjustStock(
                frame.getId(), -1, MovementType.SALE,
                "Optical order " + order.getOrderNumber(), performedByUserId,
                "OPTICAL_ORDER", order.getId(), false);

        if (deposit.compareTo(BigDecimal.ZERO) > 0) {
            paymentRepository.save(Payment.builder()
                    .opticalOrder(order)
                    .amount(deposit)
                    .method("DEPOSIT")
                    .notes("Deposit taken at order creation")
                    .build());
        }

        return toResponse(order);
    }

    @Transactional
    public OpticalOrderResponse updateStatus(UUID id, OpticalOrderStatus newStatus, UUID adminUserId, String note) {
        OpticalOrder order = getOrThrow(id);

        Set<OpticalOrderStatus> allowed = VALID_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move an optical order from " + order.getStatus() + " to " + newStatus + ".");
        }

        order.setStatus(newStatus);
        order.addStatusHistory(OpticalOrderStatusHistory.builder()
                .status(newStatus)
                .changedBy(adminUserId)
                .note(note)
                .build());
        order = opticalOrderRepository.save(order);
        return toResponse(order);
    }

    @Transactional
    public OpticalOrderResponse addPayment(UUID id, AddPaymentRequest request) {
        OpticalOrder order = getOrThrow(id);

        Payment payment = Payment.builder()
                .opticalOrder(order)
                .amount(request.amount())
                .method(request.method())
                .notes(request.notes())
                .build();
        paymentRepository.save(payment);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OpticalOrderResponse> listForCustomer(UUID customerId) {
        return opticalOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OpticalOrderResponse getDetail(UUID id, UUID customerId, boolean isAdmin) {
        OpticalOrder order = isAdmin
                ? getOrThrow(id)
                : opticalOrderRepository.findByIdAndCustomerId(id, customerId)
                        .orElseThrow(() -> new ResourceNotFoundException("Optical order not found."));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OpticalOrderListItem> listAll(String status, String q, int page, int size) {
        Specification<OpticalOrder> spec = Specification.where(null);
        if (status != null && !status.isBlank()) {
            try {
                spec = spec.and(OpticalOrderSpecifications.status(OpticalOrderStatus.valueOf(status.toUpperCase())));
            } catch (IllegalArgumentException ignored) {
                // unrecognized status filter — ignore rather than 400, matches OrderService's list endpoint
            }
        }
        if (q != null && !q.isBlank()) {
            List<UUID> matchingUserIds = userRepository.findByEmailContainingIgnoreCase(q).stream()
                    .map(User::getId)
                    .toList();
            Specification<OpticalOrder> qSpec = OpticalOrderSpecifications.orderNumberContains(q);
            if (!matchingUserIds.isEmpty()) {
                qSpec = qSpec.or(OpticalOrderSpecifications.customerIdIn(matchingUserIds));
            }
            spec = spec.and(qSpec);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OpticalOrder> result = opticalOrderRepository.findAll(spec, pageable);

        Map<UUID, User> users = resolveUsers(result.getContent().stream().map(OpticalOrder::getCustomerId).toList());
        Map<UUID, Product> frames = resolveFrames(result.getContent().stream().map(OpticalOrder::getFrameProductId).toList());
        List<OpticalOrderListItem> items = result.getContent().stream()
                .map(o -> new OpticalOrderListItem(
                        o.getId(), o.getOrderNumber(), o.getStatus().name(),
                        displayName(users.get(o.getCustomerId())),
                        users.get(o.getCustomerId()) == null ? null : users.get(o.getCustomerId()).getEmail(),
                        o.getFrameProductId() == null ? null : nameOrNull(frames.get(o.getFrameProductId())),
                        o.getTotal(),
                        paymentRepository.sumPaidForOpticalOrder(o.getId()),
                        o.getCreatedAt()
                ))
                .toList();
        return new PagedResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private String generateOrderNumber() {
        long seq = opticalOrderRepository.nextOrderNumberSequence();
        int year = OffsetDateTime.now().getYear();
        return String.format("OPT-%d-%04d", year, seq);
    }

    private OpticalOrder getOrThrow(UUID id) {
        return opticalOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Optical order not found."));
    }

    private OpticalOrderResponse toResponse(OpticalOrder order) {
        User customer = userRepository.findById(order.getCustomerId()).orElse(null);

        FrameSummary frame = order.getFrameProductId() == null ? null
                : productRepository.findById(order.getFrameProductId()).map(this::toFrameSummary).orElse(null);
        PrescriptionResponse prescription = order.getPrescriptionId() == null ? null
                : prescriptionService.getById(order.getPrescriptionId()).orElse(null);
        LensResponse rightLens = order.getRightLensId() == null ? null
                : lensRepository.findById(order.getRightLensId()).map(this::toLensResponse).orElse(null);
        LensResponse leftLens = order.getLeftLensId() == null ? null
                : lensRepository.findById(order.getLeftLensId()).map(this::toLensResponse).orElse(null);
        List<LensCoatingResponse> coatings = order.getCoatings().stream()
                .map(c -> new LensCoatingResponse(c.getId(), c.getName(), c.getExtraPrice()))
                .sorted((a, b) -> a.name().compareToIgnoreCase(b.name()))
                .toList();

        Map<UUID, User> statusUsers = resolveUsers(
                order.getStatusHistory().stream().map(OpticalOrderStatusHistory::getChangedBy).toList());
        List<OpticalOrderStatusHistoryResponse> history = order.getStatusHistory().stream()
                .map(h -> new OpticalOrderStatusHistoryResponse(
                        h.getStatus() == null ? null : h.getStatus().name(),
                        h.getChangedBy(),
                        statusUsers.get(h.getChangedBy()) == null ? null : statusUsers.get(h.getChangedBy()).getEmail(),
                        h.getChangedAt(),
                        h.getNote()
                ))
                .toList();

        List<Payment> payments = paymentRepository.findByOpticalOrderIdOrderByPaidAtAsc(order.getId());
        List<PaymentResponse> paymentResponses = payments.stream()
                .map(p -> new PaymentResponse(p.getId(), p.getAmount(), p.getMethod(), p.getPaidAt(), p.getNotes()))
                .toList();
        BigDecimal totalPaid = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = order.getTotal().subtract(totalPaid);

        return new OpticalOrderResponse(
                order.getId(), order.getOrderNumber(), order.getStatus().name(),
                order.getCustomerId(), displayName(customer), customer == null ? null : customer.getEmail(),
                frame, prescription, rightLens, leftLens, coatings,
                order.getTotal(), order.getDepositPaid(), totalPaid, remaining,
                order.getNotes(), history, paymentResponses,
                order.getCreatedAt(), order.getUpdatedAt()
        );
    }

    private FrameSummary toFrameSummary(Product product) {
        String imageUrl = product.getImages().stream().findFirst()
                .map(img -> toAbsoluteUrl(img.getUrl())).orElse(null);
        return new FrameSummary(product.getId(), product.getName(), product.getSku(),
                product.getSellingPrice(), product.getStockQuantity(), imageUrl);
    }

    private LensResponse toLensResponse(Lens lens) {
        return new LensResponse(
                lens.getId(), lens.getManufacturer(), lens.getBrand(), lens.getLensType().name(),
                lens.getMaterial(), lens.getDesign(), lens.getDiameter(), lens.getBaseCurve(),
                lens.getPurchasePrice(), lens.getSellingPrice(), lens.getSupplierId(),
                lens.isActive(), lens.getCreatedAt(),
                lens.getImages().stream()
                        .map(img -> new LensImageSummary(img.getId(), toAbsoluteUrl(img.getUrl())))
                        .toList()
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

    private Map<UUID, Product> resolveFrames(List<UUID> ids) {
        List<UUID> distinct = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return Map.of();
        }
        return productRepository.findAllById(distinct).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
    }

    private String nameOrNull(Product product) {
        return product == null ? null : product.getName();
    }

    private String displayName(User user) {
        if (user == null) {
            return null;
        }
        return (user.getFirstName() + " " + user.getLastName()).trim();
    }
}
