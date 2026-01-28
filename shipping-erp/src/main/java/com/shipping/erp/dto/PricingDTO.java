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
public class PricingDTO {

    private Long priceId;

    @NotBlank(message = "Origin port is required")
    @Size(max = 100, message = "Origin port must be less than 100 characters")
    private String originPort;

    @NotBlank(message = "Destination port is required")
    @Size(max = 100, message = "Destination port must be less than 100 characters")
    private String destinationPort;

    @NotBlank(message = "Container type is required")
    private String containerType;

    @NotNull(message = "Base rate is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base rate must be positive")
    private BigDecimal baseRate;

    @DecimalMin(value = "0.0", message = "Fuel surcharge must be non-negative")
    private BigDecimal fuelSurcharge;

    @DecimalMin(value = "0.0", message = "Peak season surcharge must be non-negative")
    private BigDecimal peakSeasonSurcharge;

    @DecimalMin(value = "0.0", message = "Security surcharge must be non-negative")
    private BigDecimal securitySurcharge;

    private String currency;

    @NotNull(message = "Valid from date is required")
    private LocalDate validFrom;

    @NotNull(message = "Valid to date is required")
    private LocalDate validTo;

    @Size(max = 100, message = "Carrier must be less than 100 characters")
    private String carrier;

    @Min(value = 1, message = "Transit time must be at least 1 day")
    private Integer transitTime;

    @Size(max = 30, message = "Frequency must be less than 30 characters")
    private String frequency;

    private String status;
}
