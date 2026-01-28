package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "SHIPMENTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "shipment_seq")
    @SequenceGenerator(name = "shipment_seq", sequenceName = "SHIPMENT_SEQ", allocationSize = 1)
    @Column(name = "SHIPMENT_ID")
    private Long shipmentId;

    @Column(name = "SHIPMENT_NUMBER", nullable = false, unique = true, length = 50)
    private String shipmentNumber;

    @Column(name = "BL_NUMBER", unique = true, length = 50)
    private String blNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    @JsonIgnoreProperties({"shipments", "invoices", "payments"})
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRICING_ID")
    @JsonIgnoreProperties({"shipments"})
    private Pricing pricing;

    @Column(name = "ORIGIN_PORT", length = 100)
    private String originPort;

    @Column(name = "DESTINATION_PORT", length = 100)
    private String destinationPort;

    @Column(name = "VESSEL_NAME", length = 100)
    private String vesselName;

    @Column(name = "VOYAGE_NUMBER", length = 50)
    private String voyageNumber;

    @Column(name = "BOOKING_DATE")
    private LocalDate bookingDate;

    @Column(name = "DEPARTURE_DATE")
    private LocalDate departureDate;

    @Column(name = "ARRIVAL_DATE")
    private LocalDate arrivalDate;

    @Column(name = "ESTIMATED_DELIVERY_DATE")
    private LocalDate estimatedDeliveryDate;

    @Column(name = "CURRENT_STATUS", length = 20)
    @Builder.Default
    private String currentStatus = "booked";

    @Lob
    @Column(name = "CARGO_DESCRIPTION")
    private String cargoDescription;

    @Column(name = "CONTAINER_TYPE", length = 20)
    @Builder.Default
    private String containerType = "20ft";

    @Column(name = "CONTAINER_QUANTITY")
    @Builder.Default
    private Integer containerQuantity = 1;

    @Column(name = "TOTAL_WEIGHT", precision = 10, scale = 2)
    private BigDecimal totalWeight;

    @Column(name = "AGREED_FREIGHT_RATE", precision = 12, scale = 2)
    private BigDecimal agreedFreightRate;

    @Column(name = "AGREED_CURRENCY", length = 3)
    @Builder.Default
    private String agreedCurrency = "EUR";

    @Lob
    @Column(name = "NOTES")
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @JsonIgnore
    @OneToOne(mappedBy = "shipment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Invoice invoice;

    @JsonIgnore
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<Cost> costs = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("eventDate ASC")
    @Builder.Default
    private List<Tracking> trackingEvents = new ArrayList<>();

    // Helper methods
    public void addCost(Cost cost) {
        costs.add(cost);
        cost.setShipment(this);
    }

    public void addTrackingEvent(Tracking tracking) {
        trackingEvents.add(tracking);
        tracking.setShipment(this);
    }
}
