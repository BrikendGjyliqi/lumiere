package com.lumiere.api.cart;

import com.lumiere.api.cart.dto.CartItemResponse;
import com.lumiere.api.cart.dto.CartResponse;
import com.lumiere.api.catalog.Product;
import com.lumiere.api.catalog.ProductRepository;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.InsufficientStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(Cart.builder().userId(userId).build()));
    }

    // Raw entities for OrderService's checkout flow — DTO mapping there would just be undone.
    @Transactional
    public List<CartItem> getCartItemEntities(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        return cartItemRepository.findByCartId(cart.getId());
    }

    @Transactional
    public CartResponse addItem(UUID userId, UUID productId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = getActiveProductOrThrow(productId);

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElse(null);
        int requestedTotal = (item == null ? 0 : item.getQuantity()) + quantity;

        if (requestedTotal > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQuantity() + " left of " + product.getName() + ".");
        }

        if (item == null) {
            item = CartItem.builder().cart(cart).product(product).quantity(quantity).build();
        } else {
            item.setQuantity(requestedTotal);
        }
        cartItemRepository.save(item);

        return getCart(userId);
    }

    @Transactional
    public CartResponse updateQuantity(UUID userId, UUID productId, int quantity) {
        Cart cart = getOrCreateCart(userId);

        if (quantity <= 0) {
            cartItemRepository.deleteByCartIdAndProductId(cart.getId(), productId);
            return getCart(userId);
        }

        Product product = getActiveProductOrThrow(productId);
        if (quantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQuantity() + " left of " + product.getName() + ".");
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseGet(() -> CartItem.builder().cart(cart).product(product).quantity(0).build());
        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return getCart(userId);
    }

    @Transactional
    public CartResponse removeItem(UUID userId, UUID productId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartIdAndProductId(cart.getId(), productId);
        return getCart(userId);
    }

    @Transactional
    public void clearCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartItemResponse> items = cartItemRepository.findByCartId(cart.getId()).stream()
                .map(this::toItemResponse)
                .toList();
        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int itemCount = items.stream().mapToInt(CartItemResponse::quantity).sum();
        return new CartResponse(items, subtotal, itemCount);
    }

    private CartItemResponse toItemResponse(CartItem item) {
        Product product = item.getProduct();
        BigDecimal lineTotal = product.getSellingPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        String imageUrl = product.getImages().stream().findFirst()
                .map(img -> toAbsoluteUrl(img.getUrl())).orElse(null);
        return new CartItemResponse(
                product.getId(),
                product.getName(),
                imageUrl,
                product.getSellingPrice(),
                item.getQuantity(),
                product.getStockQuantity(),
                lineTotal,
                product.isActive()
        );
    }

    private Product getActiveProductOrThrow(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product not found.");
        }
        return product;
    }

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }
}
