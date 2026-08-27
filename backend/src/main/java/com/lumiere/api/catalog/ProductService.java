package com.lumiere.api.catalog;

import com.lumiere.api.catalog.dto.BrandSummary;
import com.lumiere.api.catalog.dto.CategorySummary;
import com.lumiere.api.catalog.dto.FrameDetailsRequest;
import com.lumiere.api.catalog.dto.FrameDetailsResponse;
import com.lumiere.api.catalog.dto.PagedResponse;
import com.lumiere.api.catalog.dto.ProductCreateRequest;
import com.lumiere.api.catalog.dto.ProductImageSummary;
import com.lumiere.api.catalog.dto.ProductListItem;
import com.lumiere.api.catalog.dto.ProductResponse;
import com.lumiere.api.catalog.dto.ProductSearchFilters;
import com.lumiere.api.catalog.dto.ProductUpdateRequest;
import com.lumiere.api.catalog.exception.ResourceNotFoundException;
import com.lumiere.api.inventory.InventoryService;
import com.lumiere.api.storage.FileStorageService;
import com.lumiere.api.storage.UnsupportedFileTypeException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final int MAX_IMAGES_PER_PRODUCT = 6;
    private static final BigDecimal DEFAULT_VAT_RATE = new BigDecimal("18.00");
    private static final int DEFAULT_MIN_STOCK = 3;

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;
    private final InventoryService inventoryService;

    @Transactional
    public ProductResponse create(ProductCreateRequest request, UUID performedByUserId) {
        Product product = new Product();
        applyRequest(product, request.sku(), request.barcode(), request.name(), request.description(),
                request.brandId(), request.categoryId(), request.purchasePrice(), request.sellingPrice(),
                request.vatRate(), request.gender(), request.minStock(),
                request.active(), request.frameDetails());

        product = productRepository.save(product);

        // Stock starts at 0 and is set through InventoryService so the very first stock
        // entry is an auditable PURCHASE movement, not a silent write on insert.
        if (request.stockQuantity() != null && request.stockQuantity() != 0) {
            inventoryService.recordInitialPurchase(product.getId(), request.stockQuantity(), performedByUserId);
        }

        return toResponse(product);
    }

    @Transactional
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = getEntityOrThrow(id);
        applyRequest(product, request.sku(), request.barcode(), request.name(), request.description(),
                request.brandId(), request.categoryId(), request.purchasePrice(), request.sellingPrice(),
                request.vatRate(), request.gender(), request.minStock(),
                request.active(), request.frameDetails());

        product = productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    public void delete(UUID id) {
        Product product = getEntityOrThrow(id);
        // Hard-deletes for now since no orders reference products yet. Once they do, swap this
        // call for `product.setActive(false); productRepository.save(product);` (soft delete).
        hardDelete(product);
    }

    private void hardDelete(Product product) {
        for (ProductImage image : product.getImages()) {
            fileStorageService.delete(image.getUrl());
        }
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id, boolean isAdmin) {
        Product product = getEntityOrThrow(id);
        if (!product.isActive() && !isAdmin) {
            throw new ResourceNotFoundException("Product not found.");
        }
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductListItem> search(ProductSearchFilters filters, int page, int size, boolean isAdmin) {
        // Public callers only ever see active products; an authenticated admin browsing the
        // catalog needs to see (and be able to re-enable) deactivated ones too.
        Specification<Product> spec = isAdmin
                ? Specification.where(null)
                : Specification.where(ProductSpecifications.active());

        if (filters.categorySlug() != null && !filters.categorySlug().isBlank()) {
            spec = spec.and(ProductSpecifications.categorySlug(filters.categorySlug()));
        }
        if (filters.brandId() != null) {
            spec = spec.and(ProductSpecifications.brandId(filters.brandId()));
        }
        if (filters.gender() != null) {
            spec = spec.and(ProductSpecifications.gender(filters.gender()));
        }
        if (filters.q() != null && !filters.q().isBlank()) {
            spec = spec.and(ProductSpecifications.nameOrDescriptionContains(filters.q()));
        }
        if (filters.minPrice() != null) {
            spec = spec.and(ProductSpecifications.priceGreaterThanOrEqual(filters.minPrice()));
        }
        if (filters.maxPrice() != null) {
            spec = spec.and(ProductSpecifications.priceLessThanOrEqual(filters.maxPrice()));
        }

        Pageable pageable = PageRequest.of(page, size, resolveSort(filters.sort()));
        var result = productRepository.findAll(spec, pageable);

        return new PagedResponse<>(
                result.getContent().stream().map(this::toListItem).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional
    public ProductResponse uploadImages(UUID productId, List<MultipartFile> files) {
        Product product = getEntityOrThrow(productId);

        if (product.getImages().size() + files.size() > MAX_IMAGES_PER_PRODUCT) {
            throw new UnsupportedFileTypeException(
                    "A product may have at most " + MAX_IMAGES_PER_PRODUCT + " images.");
        }

        int nextSortOrder = product.getImages().size();
        for (MultipartFile file : files) {
            String url = fileStorageService.store(file);
            product.addImage(ProductImage.builder()
                    .url(url)
                    .sortOrder(nextSortOrder++)
                    .build());
        }

        product = productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        Product product = getEntityOrThrow(productId);
        ProductImage image = product.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Image not found."));

        product.removeImage(image);
        fileStorageService.delete(image.getUrl());
        productRepository.save(product);
    }

    private Sort resolveSort(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "sellingPrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "sellingPrice");
            // No rating data exists yet; fall back to newest-first until ratings are modeled.
            case "newest", "rating" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private void applyRequest(
            Product product, String sku, String barcode, String name, String description,
            UUID brandId, UUID categoryId, BigDecimal purchasePrice, BigDecimal sellingPrice,
            BigDecimal vatRate, Gender gender, Integer minStock,
            Boolean active, FrameDetailsRequest frameDetailsRequest
    ) {
        product.setSku(sku);
        product.setBarcode(barcode);
        product.setName(name);
        product.setDescription(description);
        product.setBrand(brandId == null ? null : getBrandOrThrow(brandId));
        product.setCategory(getCategoryOrThrow(categoryId));
        product.setPurchasePrice(purchasePrice);
        product.setSellingPrice(sellingPrice);
        product.setVatRate(vatRate != null ? vatRate : DEFAULT_VAT_RATE);
        product.setGender(gender);
        // stock_quantity is intentionally not set here — it only ever changes through
        // InventoryService, so every change is an auditable StockMovement.
        product.setMinStock(minStock != null ? minStock : DEFAULT_MIN_STOCK);
        product.setActive(active != null ? active : true);

        if (frameDetailsRequest == null) {
            product.setFrameDetails(null);
        } else {
            FrameDetails details = product.getFrameDetails() != null ? product.getFrameDetails() : new FrameDetails();
            details.setColor(frameDetailsRequest.color());
            details.setSize(frameDetailsRequest.size());
            details.setBridge(frameDetailsRequest.bridge());
            details.setTemple(frameDetailsRequest.temple());
            details.setMaterial(frameDetailsRequest.material());
            details.setShape(frameDetailsRequest.shape());
            product.setFrameDetails(details);
        }
    }

    private Product getEntityOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
    }

    private Brand getBrandOrThrow(UUID id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found."));
    }

    private Category getCategoryOrThrow(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getBarcode(),
                product.getName(),
                product.getDescription(),
                toBrandSummary(product.getBrand()),
                toCategorySummary(product.getCategory()),
                product.getPurchasePrice(),
                product.getSellingPrice(),
                product.getVatRate(),
                product.getGender() != null ? product.getGender().name() : null,
                product.getStockQuantity(),
                product.getMinStock(),
                product.isActive(),
                product.getImages().stream().map(img -> toAbsoluteUrl(img.getUrl())).toList(),
                product.getImages().stream()
                        .map(img -> new ProductImageSummary(img.getId(), toAbsoluteUrl(img.getUrl())))
                        .toList(),
                toFrameDetailsResponse(product.getFrameDetails()),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    private ProductListItem toListItem(Product product) {
        String imageUrl = product.getImages().stream().findFirst()
                .map(img -> toAbsoluteUrl(img.getUrl())).orElse(null);
        return new ProductListItem(
                product.getId(),
                product.getName(),
                product.getSku(),
                toBrandSummary(product.getBrand()),
                toCategorySummary(product.getCategory()),
                product.getSellingPrice(),
                product.getGender() != null ? product.getGender().name() : null,
                product.getStockQuantity(),
                product.isActive(),
                imageUrl
        );
    }

    private String toAbsoluteUrl(String relativeUrl) {
        if (relativeUrl == null) {
            return null;
        }
        // Built from the current request's scheme/host so it resolves correctly whether the
        // API is hit directly on localhost or through a future reverse proxy/domain.
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(relativeUrl).toUriString();
    }

    private BrandSummary toBrandSummary(Brand brand) {
        return brand == null ? null : new BrandSummary(brand.getId(), brand.getName());
    }

    private CategorySummary toCategorySummary(Category category) {
        return category == null ? null : new CategorySummary(category.getId(), category.getName(), category.getSlug());
    }

    private FrameDetailsResponse toFrameDetailsResponse(FrameDetails details) {
        if (details == null) {
            return null;
        }
        return new FrameDetailsResponse(
                details.getColor(), details.getSize(), details.getBridge(),
                details.getTemple(), details.getMaterial(), details.getShape()
        );
    }
}
