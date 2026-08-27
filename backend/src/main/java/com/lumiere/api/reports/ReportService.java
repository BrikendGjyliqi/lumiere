package com.lumiere.api.reports;

import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.inventory.StockMovement;
import com.lumiere.api.inventory.StockMovementRepository;
import com.lumiere.api.order.Order;
import com.lumiere.api.order.OrderItemRepository;
import com.lumiere.api.order.OrderRepository;
import com.lumiere.api.order.OrderStatus;
import com.lumiere.api.order.OrderStatusHistory;
import com.lumiere.api.order.OrderStatusHistoryRepository;
import com.lumiere.api.order.PaymentRepository;
import com.lumiere.api.reports.dto.ActivityItemResponse;
import com.lumiere.api.reports.dto.DashboardSummaryResponse;
import com.lumiere.api.reports.dto.NamedSalesStatResponse;
import com.lumiere.api.reports.dto.RevenuePointResponse;
import com.lumiere.api.reports.dto.TopProductStatResponse;
import com.lumiere.api.reports.projection.NamedSalesStat;
import com.lumiere.api.user.Role;
import com.lumiere.api.user.User;
import com.lumiere.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final List<OrderStatus> EXCLUDED_STATUSES = List.of(OrderStatus.CANCELLED, OrderStatus.PENDING);
    private static final List<String> EXCLUDED_STATUS_NAMES = List.of("CANCELLED", "PENDING");
    private static final Set<String> VALID_GRANULARITIES = Set.of("day", "week", "month");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository stockMovementRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startOfToday = now.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
        OffsetDateTime startOfTomorrow = startOfToday.plusDays(1);
        OffsetDateTime startOfYesterday = startOfToday.minusDays(1);

        OffsetDateTime startOfMonth = startOfToday.withDayOfMonth(1);
        OffsetDateTime startOfNextMonth = startOfMonth.plusMonths(1);
        OffsetDateTime startOfPrevMonth = startOfMonth.minusMonths(1);

        BigDecimal todayRevenue = orderRepository.sumRevenue(EXCLUDED_STATUSES, startOfToday, startOfTomorrow);
        BigDecimal todayRevenuePrevious = orderRepository.sumRevenue(EXCLUDED_STATUSES, startOfYesterday, startOfToday);

        BigDecimal monthRevenue = orderRepository.sumRevenue(EXCLUDED_STATUSES, startOfMonth, startOfNextMonth);
        BigDecimal monthRevenuePrevious = orderRepository.sumRevenue(EXCLUDED_STATUSES, startOfPrevMonth, startOfMonth);

        long ordersToday = orderRepository.countOrders(startOfToday, startOfTomorrow);
        long ordersTodayPrevious = orderRepository.countOrders(startOfYesterday, startOfToday);

        long ordersMonth = orderRepository.countOrders(startOfMonth, startOfNextMonth);
        long ordersMonthPrevious = orderRepository.countOrders(startOfPrevMonth, startOfMonth);

        long customerCount = userRepository.countByRole(Role.CUSTOMER);
        long customerCountPrevious = customerCount - userRepository.countNewCustomers(startOfMonth, startOfNextMonth);

        BigDecimal grossProfitMonth = orderItemRepository.sumGrossProfit(EXCLUDED_STATUS_NAMES, startOfMonth, startOfNextMonth);
        BigDecimal grossProfitMonthPrevious = orderItemRepository.sumGrossProfit(EXCLUDED_STATUS_NAMES, startOfPrevMonth, startOfMonth);

        return new DashboardSummaryResponse(
                todayRevenue, todayRevenuePrevious,
                monthRevenue, monthRevenuePrevious,
                ordersToday, ordersTodayPrevious,
                ordersMonth, ordersMonthPrevious,
                orderRepository.countByStatus(OrderStatus.PENDING),
                productRepository.countLowStockExcludingOutOfStock(),
                productRepository.countOutOfStock(),
                customerCount, customerCountPrevious,
                orderRepository.sumOutstandingPayments(),
                grossProfitMonth, grossProfitMonthPrevious
        );
    }

    @Transactional(readOnly = true)
    public List<RevenuePointResponse> getRevenueSeries(OffsetDateTime from, OffsetDateTime to, String granularity) {
        String safeGranularity = VALID_GRANULARITIES.contains(granularity) ? granularity : "day";
        DateTimeFormatter formatter = safeGranularity.equals("month")
                ? DateTimeFormatter.ofPattern("yyyy-MM")
                : DateTimeFormatter.ofPattern("yyyy-MM-dd");

        return orderRepository.revenueSeries(safeGranularity, EXCLUDED_STATUS_NAMES, from, to).stream()
                .map(p -> new RevenuePointResponse(
                        p.getPeriod().atZone(ZoneId.systemDefault()).format(formatter),
                        p.getRevenue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TopProductStatResponse> getTopProducts(OffsetDateTime from, OffsetDateTime to, int limit, String by) {
        var stats = "quantity".equalsIgnoreCase(by)
                ? orderItemRepository.topProductsByQuantity(EXCLUDED_STATUS_NAMES, from, to, limit)
                : orderItemRepository.topProductsByRevenue(EXCLUDED_STATUS_NAMES, from, to, limit);

        return stats.stream()
                .map(s -> new TopProductStatResponse(s.getProductId(), s.getProductName(), s.getTotalQuantity(), s.getTotalRevenue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NamedSalesStatResponse> getSalesByCategory(OffsetDateTime from, OffsetDateTime to) {
        return map(orderItemRepository.salesByCategory(EXCLUDED_STATUS_NAMES, from, to));
    }

    @Transactional(readOnly = true)
    public List<NamedSalesStatResponse> getSalesByBrand(OffsetDateTime from, OffsetDateTime to) {
        return map(orderItemRepository.salesByBrand(EXCLUDED_STATUS_NAMES, from, to));
    }

    @Transactional(readOnly = true)
    public List<NamedSalesStatResponse> getSalesByPaymentMethod(OffsetDateTime from, OffsetDateTime to) {
        return map(paymentRepository.salesByPaymentMethod(from, to));
    }

    private List<NamedSalesStatResponse> map(List<NamedSalesStat> stats) {
        return stats.stream().map(s -> new NamedSalesStatResponse(s.getName(), s.getRevenue(), s.getQuantity())).toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityItemResponse> getRecentActivity(int limit) {
        List<ActivityItemResponse> items = new ArrayList<>();

        List<Order> recentOrders = orderRepository.findTop20ByOrderByCreatedAtDesc();
        List<StockMovement> recentMovements = stockMovementRepository.findTop20ByOrderByCreatedAtDesc();
        List<OrderStatusHistory> recentStatusChanges =
                orderStatusHistoryRepository.findTop20ByStatusNotOrderByChangedAtDesc(OrderStatus.PENDING);

        Set<UUID> userIds = new java.util.HashSet<>();
        recentOrders.forEach(o -> userIds.add(o.getUserId()));
        recentStatusChanges.forEach(h -> {
            if (h.getChangedBy() != null) userIds.add(h.getChangedBy());
        });
        Map<UUID, User> users = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        for (Order order : recentOrders) {
            User user = users.get(order.getUserId());
            String customerName = user == null ? "a customer" : (user.getFirstName() + " " + user.getLastName()).trim();
            items.add(new ActivityItemResponse(
                    "ORDER_CREATED",
                    "New order #" + order.getOrderNumber() + " — " + customerName + " — €" + order.getTotal(),
                    order.getCreatedAt()
            ));
        }

        for (StockMovement movement : recentMovements) {
            String productName = movement.getProduct() == null ? "a product" : movement.getProduct().getName();
            String sign = movement.getQuantityChange() >= 0 ? "+" : "";
            items.add(new ActivityItemResponse(
                    "STOCK_UPDATED",
                    "Stock updated — " + productName + " — " + sign + movement.getQuantityChange()
                            + " unit" + (Math.abs(movement.getQuantityChange()) == 1 ? "" : "s") + " (" + movement.getType() + ")",
                    movement.getCreatedAt()
            ));
        }

        for (OrderStatusHistory history : recentStatusChanges) {
            Order order = history.getOrder();
            User user = users.get(history.getChangedBy());
            String actor = user == null ? "System" : (user.getFirstName() + " " + user.getLastName()).trim();
            String statusLabel = history.getStatus() == null ? "updated" : history.getStatus().name().toLowerCase();
            items.add(new ActivityItemResponse(
                    "ORDER_STATUS_CHANGED",
                    "Order " + statusLabel + " — " + actor + " — Order #" + (order == null ? "?" : order.getOrderNumber()),
                    history.getChangedAt()
            ));
        }

        return items.stream()
                .sorted(Comparator.comparing(ActivityItemResponse::timestamp).reversed())
                .limit(limit)
                .toList();
    }

    @Transactional(readOnly = true)
    public String exportOrdersCsv(OffsetDateTime from, OffsetDateTime to) {
        StringBuilder csv = new StringBuilder("Order Number,Customer,Status,Subtotal,VAT,Shipping,Total,Created At\n");
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> (from == null || !o.getCreatedAt().isBefore(from)) && (to == null || o.getCreatedAt().isBefore(to)))
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .toList();

        Map<UUID, User> users = userRepository.findAllById(orders.stream().map(Order::getUserId).distinct().toList())
                .stream().collect(Collectors.toMap(User::getId, u -> u));

        for (Order o : orders) {
            User user = users.get(o.getUserId());
            String customerName = user == null ? "" : csvEscape((user.getFirstName() + " " + user.getLastName()).trim());
            csv.append(csvEscape(o.getOrderNumber())).append(',')
                    .append(customerName).append(',')
                    .append(o.getStatus()).append(',')
                    .append(o.getSubtotal()).append(',')
                    .append(o.getVatTotal()).append(',')
                    .append(o.getShippingFee()).append(',')
                    .append(o.getTotal()).append(',')
                    .append(o.getCreatedAt())
                    .append('\n');
        }
        return csv.toString();
    }

    @Transactional(readOnly = true)
    public String exportInventoryCsv() {
        StringBuilder csv = new StringBuilder("SKU,Name,Category,Brand,Selling Price,Stock Quantity,Min Stock,Active\n");
        productRepository.findAll().forEach(p -> csv
                .append(csvEscape(p.getSku())).append(',')
                .append(csvEscape(p.getName())).append(',')
                .append(csvEscape(p.getCategory() == null ? "" : p.getCategory().getName())).append(',')
                .append(csvEscape(p.getBrand() == null ? "" : p.getBrand().getName())).append(',')
                .append(p.getSellingPrice()).append(',')
                .append(p.getStockQuantity()).append(',')
                .append(p.getMinStock()).append(',')
                .append(p.isActive())
                .append('\n'));
        return csv.toString();
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
