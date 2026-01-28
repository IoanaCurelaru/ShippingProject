package com.shipping.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYMENTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @SequenceGenerator(name = "payment_seq", sequenceName = "PAYMENT_SEQ", allocationSize = 1)
    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INVOICE_ID", nullable = false)
    @JsonIgnoreProperties({"payments", "shipment", "customer"})
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    @JsonIgnoreProperties({"shipments", "invoices", "payments"})
    private Customer customer;

    @Column(name = "PAYMENT_DATE", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "PAYMENT_AMOUNT", nullable = false, precision = 12, scale = 2)
    private BigDecimal paymentAmount;

    @Column(name = "CURRENCY", length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Column(name = "PAYMENT_METHOD", nullable = false, length = 20)
    private String paymentMethod;

    @Column(name = "TRANSACTION_REFERENCE", length = 100)
    private String transactionReference;

    @Column(name = "BANK_NAME", length = 100)
    private String bankName;

    @Column(name = "BANK_ACCOUNT", length = 50)
    private String bankAccount;

    @Column(name = "REFERENCE_CODE", length = 20)
    private String referenceCode;

    @Column(name = "CREATED_BY", length = 50)
    private String createdBy;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    // Derived field - payment year
    @Transient
    public Integer getPaymentYear() {
        return paymentDate != null ? paymentDate.getYear() : null;
    }
}
