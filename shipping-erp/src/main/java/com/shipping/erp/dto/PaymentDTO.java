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
public class PaymentDTO {

    private Long paymentId;

    @NotNull(message = "Invoice ID is required")
    private Long invoiceId;

    private Long customerId;

    private LocalDate paymentDate;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Payment amount must be positive")
    private BigDecimal paymentAmount;

    private String currency;

    @NotBlank(message = "Payment method is required")
    @Size(max = 30, message = "Payment method must be less than 30 characters")
    private String paymentMethod;

    @Size(max = 50, message = "Transaction reference must be less than 50 characters")
    private String transactionReference;

    @Size(max = 100, message = "Bank name must be less than 100 characters")
    private String bankName;

    @Size(max = 50, message = "Bank account must be less than 50 characters")
    private String bankAccount;

    @Size(max = 30, message = "Reference code must be less than 30 characters")
    private String referenceCode;

    @Size(max = 50, message = "Created by must be less than 50 characters")
    private String createdBy;
}
