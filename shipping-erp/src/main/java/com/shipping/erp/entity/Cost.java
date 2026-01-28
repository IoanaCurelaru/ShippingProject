package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "COSTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cost {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cost_seq")
    @SequenceGenerator(name = "cost_seq", sequenceName = "COST_SEQ", allocationSize = 1)
    @Column(name = "COST_ID")
    private Long costId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SHIPMENT_ID", nullable = false)
    @JsonIgnoreProperties({"costs", "trackingEvents", "invoice"})
    private Shipment shipment;

    @Column(name = "COST_CATEGORY", nullable = false, length = 20)
    private String costCategory;

    @Column(name = "COST_TYPE", nullable = false, length = 30)
    private String costType;

    @Column(name = "SUPPLIER_NAME", length = 100)
    private String supplierName;

    @Column(name = "COST_DESCRIPTION", length = 200)
    private String costDescription;

    @Column(name = "AMOUNT", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY", nullable = false, length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Column(name = "EXCHANGE_RATE", precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(name = "COST_DATE")
    private LocalDate costDate;

    @Column(name = "INVOICE_RECEIVED")
    @Builder.Default
    private Integer invoiceReceived = 0;

    @Column(name = "SUPPLIER_INVOICE_NUMBER", length = 50)
    private String supplierInvoiceNumber;

    @Column(name = "PAYMENT_STATUS", length = 20)
    @Builder.Default
    private String paymentStatus = "pending";

    @Column(name = "PAYMENT_DATE")
    private LocalDate paymentDate;

    @Lob
    @Column(name = "NOTES")
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    // Calculated field - amount in EUR
    @Transient
    public BigDecimal getAmountEur() {
        if (amount != null && exchangeRate != null) {
            return amount.multiply(exchangeRate);
        }
        return amount;
    }
}
