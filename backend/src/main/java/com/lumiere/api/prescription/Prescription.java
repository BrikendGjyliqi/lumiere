package com.lumiere.api.prescription;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

// Immutable by convention: no update path exists anywhere in PrescriptionService — a
// corrected prescription is always a new row, so a customer's history is never lost.
@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "doctor_name")
    private String doctorName;

    @Column(name = "issued_at", nullable = false)
    private LocalDate issuedAt;

    @Column(name = "od_sph", precision = 4, scale = 2)
    private BigDecimal odSph;
    @Column(name = "od_cyl", precision = 4, scale = 2)
    private BigDecimal odCyl;
    @Column(name = "od_axis")
    private Integer odAxis;
    @Column(name = "od_add", precision = 4, scale = 2)
    private BigDecimal odAdd;
    @Column(name = "od_pd", precision = 4, scale = 1)
    private BigDecimal odPd;
    @Column(name = "od_prism", precision = 4, scale = 2)
    private BigDecimal odPrism;
    @Column(name = "od_base")
    private String odBase;

    @Column(name = "os_sph", precision = 4, scale = 2)
    private BigDecimal osSph;
    @Column(name = "os_cyl", precision = 4, scale = 2)
    private BigDecimal osCyl;
    @Column(name = "os_axis")
    private Integer osAxis;
    @Column(name = "os_add", precision = 4, scale = 2)
    private BigDecimal osAdd;
    @Column(name = "os_pd", precision = 4, scale = 1)
    private BigDecimal osPd;
    @Column(name = "os_prism", precision = 4, scale = 2)
    private BigDecimal osPrism;
    @Column(name = "os_base")
    private String osBase;

    @Column(name = "binocular_pd", precision = 4, scale = 1)
    private BigDecimal binocularPd;
    @Column(name = "near_pd", precision = 4, scale = 1)
    private BigDecimal nearPd;
    @Column(name = "segment_height", precision = 4, scale = 1)
    private BigDecimal segmentHeight;
    @Column(name = "vertex_distance", precision = 4, scale = 1)
    private BigDecimal vertexDistance;
    @Column(name = "pantoscopic_angle", precision = 4, scale = 1)
    private BigDecimal pantoscopicAngle;
    @Column(name = "face_form_angle", precision = 4, scale = 1)
    private BigDecimal faceFormAngle;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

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
