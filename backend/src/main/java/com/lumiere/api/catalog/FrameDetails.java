package com.lumiere.api.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "frame_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FrameDetails {

    @Id
    private UUID id;

    @OneToOne
    @JoinColumn(name = "product_id", unique = true)
    private Product product;

    private String color;

    private String size;

    private String bridge;

    private String temple;

    private String material;

    private String shape;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
