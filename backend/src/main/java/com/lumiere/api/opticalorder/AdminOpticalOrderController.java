package com.lumiere.api.opticalorder;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.opticalorder.dto.CreateOpticalOrderRequest;
import com.lumiere.api.opticalorder.dto.OpticalOrderListItem;
import com.lumiere.api.opticalorder.dto.OpticalOrderResponse;
import com.lumiere.api.opticalorder.dto.UpdateOpticalOrderStatusRequest;
import com.lumiere.api.order.dto.AddPaymentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/optical-orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOpticalOrderController {

    private final OpticalOrderService opticalOrderService;

    @GetMapping
    public PagedResponse<OpticalOrderListItem> listAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return opticalOrderService.listAll(status, q, page, size);
    }

    @GetMapping("/{id}")
    public OpticalOrderResponse getById(@PathVariable UUID id) {
        return opticalOrderService.getDetail(id, null, true);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpticalOrderResponse create(
            @Valid @RequestBody CreateOpticalOrderRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return opticalOrderService.create(request, principal.id());
    }

    @PatchMapping("/{id}/status")
    public OpticalOrderResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOpticalOrderStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return opticalOrderService.updateStatus(id, request.status(), principal.id(), request.note());
    }

    @PostMapping("/{id}/payments")
    public OpticalOrderResponse addPayment(@PathVariable UUID id, @Valid @RequestBody AddPaymentRequest request) {
        return opticalOrderService.addPayment(id, request);
    }
}
