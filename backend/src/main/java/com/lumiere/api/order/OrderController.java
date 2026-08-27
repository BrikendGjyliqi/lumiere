package com.lumiere.api.order;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.order.dto.CheckoutRequest;
import com.lumiere.api.order.dto.OrderListItem;
import com.lumiere.api.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@Valid @RequestBody CheckoutRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return orderService.checkout(principal.id(), request);
    }

    @GetMapping
    public PagedResponse<OrderListItem> myOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return orderService.listMyOrders(principal.id(), page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        boolean isAdmin = "ADMIN".equals(principal.role());
        return orderService.getOrderDetail(principal.id(), id, isAdmin);
    }
}
