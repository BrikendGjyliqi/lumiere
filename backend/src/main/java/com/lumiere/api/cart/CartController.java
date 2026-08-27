package com.lumiere.api.cart;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.cart.dto.AddItemRequest;
import com.lumiere.api.cart.dto.CartResponse;
import com.lumiere.api.cart.dto.UpdateQuantityRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal AuthenticatedUser principal) {
        return cartService.getCart(principal.id());
    }

    @PostMapping("/items")
    public CartResponse addItem(@Valid @RequestBody AddItemRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        int quantity = request.quantity() != null ? request.quantity() : 1;
        return cartService.addItem(principal.id(), request.productId(), quantity);
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateQuantity(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateQuantityRequest request,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        return cartService.updateQuantity(principal.id(), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(@PathVariable UUID productId, @AuthenticationPrincipal AuthenticatedUser principal) {
        return cartService.removeItem(principal.id(), productId);
    }

    @DeleteMapping
    public CartResponse clearCart(@AuthenticationPrincipal AuthenticatedUser principal) {
        cartService.clearCart(principal.id());
        return cartService.getCart(principal.id());
    }
}
