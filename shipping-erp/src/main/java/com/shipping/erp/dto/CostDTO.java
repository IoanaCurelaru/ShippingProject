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
public class CostDTO {

    private Long costId;

    @NotNull(message = "Shipment ID is required")
    private Long shipmentId;

    @NotBlank(message = "Cost category is required")
    @Size(max = 20, message = "Cost category must be less than 20 characters")
    private String costCategory;

    @NotBlank(message = "Cost type is required")
    @Size(max = 30, message = "Cost type must be less than 30 characters")
    private String costType;

    private LocalDate costDate;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive")
    private BigDecimal amount;

    private String currency;

    @DecimalMin(value = "0.0", inclusive = false, message = "Exchange rate must be positive")
    private BigDecimal exchangeRate;

    @Size(max = 100, message = "Vendor must be less than 100 characters")
    private String vendor;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

    @Size(max = 30, message = "Invoice number must be less than 30 characters")
    private String invoiceNumber;
}
