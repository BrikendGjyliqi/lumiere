package com.lumiere.api.order;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.order.dto.AddPaymentRequest;
import com.lumiere.api.order.dto.OrderListItem;
import com.lumiere.api.order.dto.OrderResponse;
import com.lumiere.api.order.dto.UpdateStatusRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public PagedResponse<OrderListItem> listAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return orderService.listAllOrders(status, q, page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return orderService.getOrderDetail(null, id, true);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return orderService.updateStatus(id, request.status(), principal.id(), request.note());
    }

    @PostMapping("/{id}/payments")
    public OrderResponse addPayment(@PathVariable UUID id, @Valid @RequestBody AddPaymentRequest request) {
        return orderService.addPayment(id, request);
    }
}
