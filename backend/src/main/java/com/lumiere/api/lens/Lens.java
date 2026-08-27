package com.lumiere.api.lens;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lens {

    @Id
    private UUID id;

    private String manufacturer;

    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "lens_type", nullable = false)
    private LensType lensType;

    private String material;

    private String design;

    @Column(precision = 4, scale = 1)
    private BigDecimal diameter;

    @Column(name = "base_curve", precision = 4, scale = 1)
    private BigDecimal baseCurve;

    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "selling_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "supplier_id")
    private UUID supplierId;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Builder.Default
    @OneToMany(mappedBy = "lens", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<LensImage> images = new ArrayList<>();

    public void addImage(LensImage image) {
        images.add(image);
        image.setLens(this);
    }

    public void removeImage(LensImage image) {
        images.remove(image);
        image.setLens(null);
    }

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
