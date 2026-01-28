package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "TRACKING")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tracking {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tracking_seq")
    @SequenceGenerator(name = "tracking_seq", sequenceName = "TRACKING_SEQ", allocationSize = 1)
    @Column(name = "TRACKING_ID")
    private Long trackingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SHIPMENT_ID", nullable = false)
    @JsonIgnoreProperties({"trackingEvents", "costs", "invoice"})
    private Shipment shipment;

    @Column(name = "EVENT_DATE", nullable = false)
    private LocalDateTime eventDate;

    @Column(name = "EVENT_TYPE", nullable = false, length = 20)
    private String eventType;

    @Column(name = "LOCATION", length = 200)
    private String location;

    @Lob
    @Column(name = "DESCRIPTION")
    private String description;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;
}
