package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "INVOICES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "invoice_seq")
    @SequenceGenerator(name = "invoice_seq", sequenceName = "INVOICE_SEQ", allocationSize = 1)
    @Column(name = "INVOICE_ID")
    private Long invoiceId;

    @Column(name = "INVOICE_NUMBER", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(name = "INVOICE_SERIES", nullable = false, length = 10)
    @Builder.Default
    private String invoiceSeries = "FV";

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SHIPMENT_ID", nullable = false, unique = true)
    @JsonIgnoreProperties({"invoice", "costs", "trackingEvents"})
    private Shipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    @JsonIgnoreProperties({"shipments", "invoices", "payments"})
    private Customer customer;

    @Column(name = "INVOICE_DATE", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "DUE_DATE", nullable = false)
    private LocalDate dueDate;

    @Column(name = "DELIVERY_DATE")
    private LocalDate deliveryDate;

    @Column(name = "SUBTOTAL", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "DISCOUNT_PERCENT", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "DISCOUNT_AMOUNT", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "TAXABLE_AMOUNT", precision = 12, scale = 2)
    private BigDecimal taxableAmount;

    @Column(name = "TAX_RATE", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal taxRate = new BigDecimal("19.00");

    @Column(name = "TAX_AMOUNT", precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "TOTAL_AMOUNT", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "CURRENCY", length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Column(name = "STATUS", length = 20)
    @Builder.Default
    private String status = "draft";

    @Column(name = "PAID_AMOUNT", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "BALANCE_DUE", precision = 12, scale = 2)
    private BigDecimal balanceDue;

    @Column(name = "PAYMENT_METHOD", length = 20)
    private String paymentMethod;

    @Lob
    @Column(name = "NOTES")
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Payment> payments = new ArrayList<>();

    // Calculate amounts before persist
    @PrePersist
    @PreUpdate
    public void calculateAmounts() {
        if (subtotal != null) {
            discountAmount = subtotal.multiply(discountPercent != null ? discountPercent : BigDecimal.ZERO)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            taxableAmount = subtotal.subtract(discountAmount);
            taxAmount = taxableAmount.multiply(taxRate != null ? taxRate : new BigDecimal("19"))
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            totalAmount = taxableAmount.add(taxAmount);
            balanceDue = totalAmount.subtract(paidAmount != null ? paidAmount : BigDecimal.ZERO);
        }
    }
}
