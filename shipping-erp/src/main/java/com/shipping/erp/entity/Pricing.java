package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PRICING")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pricing {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "pricing_seq")
    @SequenceGenerator(name = "pricing_seq", sequenceName = "PRICING_SEQ", allocationSize = 1)
    @Column(name = "PRICE_ID")
    private Long priceId;

    @Column(name = "ORIGIN_PORT", nullable = false, length = 100)
    private String originPort;

    @Column(name = "DESTINATION_PORT", nullable = false, length = 100)
    private String destinationPort;

    @Column(name = "CONTAINER_TYPE", nullable = false, length = 20)
    private String containerType;

    @Column(name = "BASE_RATE", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseRate;

    @Column(name = "FUEL_SURCHARGE", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal fuelSurcharge = BigDecimal.ZERO;

    @Column(name = "PEAK_SEASON_SURCHARGE", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal peakSeasonSurcharge = BigDecimal.ZERO;

    @Column(name = "SECURITY_SURCHARGE", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal securitySurcharge = BigDecimal.ZERO;

    @Column(name = "CURRENCY", length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "VALID_FROM", nullable = false)
    private LocalDate validFrom;

    @Column(name = "VALID_TO", nullable = false)
    private LocalDate validTo;

    @Column(name = "CARRIER", length = 100)
    private String carrier;

    @Column(name = "TRANSIT_TIME")
    private Integer transitTime;

    @Column(name = "FREQUENCY", length = 50)
    private String frequency;

    @Column(name = "STATUS", length = 20)
    @Builder.Default
    private String status = "active";

    @Lob
    @Column(name = "NOTES")
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @JsonIgnore
    @OneToMany(mappedBy = "pricing", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Shipment> shipments = new ArrayList<>();

    // Calculated field - total rate
    @Transient
    public BigDecimal getTotalRate() {
        return baseRate
                .add(fuelSurcharge != null ? fuelSurcharge : BigDecimal.ZERO)
                .add(peakSeasonSurcharge != null ? peakSeasonSurcharge : BigDecimal.ZERO)
                .add(securitySurcharge != null ? securitySurcharge : BigDecimal.ZERO);
    }
}
