package com.lumiere.api.catalog;

import com.lumiere.api.auth.AuthenticatedUser;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.catalog.dto.ProductCreateRequest;
import com.lumiere.api.catalog.dto.ProductListItem;
import com.lumiere.api.catalog.dto.ProductResponse;
import com.lumiere.api.catalog.dto.ProductSearchFilters;
import com.lumiere.api.catalog.dto.ProductUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductService productService;

    @GetMapping
    public PagedResponse<ProductListItem> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) UUID brand,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            @AuthenticationPrincipal AuthenticatedUser principal
    ) {
        Gender genderFilter = parseGender(gender);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        boolean isAdmin = principal != null && "ADMIN".equals(principal.role());

        ProductSearchFilters filters = new ProductSearchFilters(category, brand, genderFilter, q, minPrice, maxPrice, sort);
        return productService.search(filters, safePage, safeSize, isAdmin);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable UUID id, @AuthenticationPrincipal AuthenticatedUser principal) {
        boolean isAdmin = principal != null && "ADMIN".equals(principal.role());
        return productService.findById(id, isAdmin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(@Valid @RequestBody ProductCreateRequest request, @AuthenticationPrincipal AuthenticatedUser principal) {
        return productService.create(request, principal.id());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse update(@PathVariable UUID id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        productService.delete(id);
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse uploadImages(@PathVariable UUID id, @RequestPart("files") List<MultipartFile> files) {
        return productService.uploadImages(id, files);
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteImage(@PathVariable UUID id, @PathVariable UUID imageId) {
        productService.deleteImage(id, imageId);
    }

    private Gender parseGender(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Gender.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
