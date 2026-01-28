package com.shipping.erp.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDTO {

    private Long invoiceId;

    private String invoiceNumber;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long shipmentId;

    private LocalDate invoiceDate;

    private LocalDate dueDate;

    private BigDecimal netAmount;

    @DecimalMin(value = "0.0", message = "Tax rate must be non-negative")
    @DecimalMax(value = "100.0", message = "Tax rate must not exceed 100")
    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private BigDecimal paidAmount;

    private String currency;

    private String status;

    private String invoiceSeries;

    @NotNull(message = "Subtotal is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Subtotal must be positive")
    private BigDecimal subtotal;

    private BigDecimal discountPercent;

    private String notes;
}
