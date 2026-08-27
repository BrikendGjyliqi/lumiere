package com.lumiere.api.opticalorder;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.opticalorder.dto.OpticalOrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Read-only for customers by design — lens/coating selection is staff-driven in this phase
// (see AdminOpticalOrderController). There is no POST/PATCH under this path.
@RestController
@RequestMapping("/api/optical-orders/mine")
@RequiredArgsConstructor
public class OpticalOrderController {

    private final OpticalOrderService opticalOrderService;

    @GetMapping
    public List<OpticalOrderResponse> myOpticalOrders(@AuthenticationPrincipal AuthenticatedUser principal) {
        return opticalOrderService.listForCustomer(principal.id());
    }

    @GetMapping("/{id}")
    public OpticalOrderResponse getOne(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        return opticalOrderService.getDetail(id, principal.id(), false);
    }
}
