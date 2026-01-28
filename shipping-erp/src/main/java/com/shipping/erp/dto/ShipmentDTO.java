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
public class ShipmentDTO {

    private Long shipmentId;

    @Size(max = 30, message = "Shipment number must be less than 30 characters")
    private String shipmentNumber;

    @Size(max = 30, message = "BL number must be less than 30 characters")
    private String blNumber;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private Long pricingId;

    @NotBlank(message = "Origin port is required")
    @Size(max = 100, message = "Origin port must be less than 100 characters")
    private String originPort;

    @NotBlank(message = "Destination port is required")
    @Size(max = 100, message = "Destination port must be less than 100 characters")
    private String destinationPort;

    @Size(max = 100, message = "Vessel name must be less than 100 characters")
    private String vesselName;

    @Size(max = 20, message = "Voyage number must be less than 20 characters")
    private String voyageNumber;

    private LocalDate bookingDate;

    private LocalDate departureDate;

    private LocalDate arrivalDate;

    private LocalDate estimatedDeliveryDate;

    private LocalDate actualArrivalDate;

    private String currentStatus;

    @NotBlank(message = "Container type is required")
    private String containerType;

    @NotNull(message = "Container quantity is required")
    @Min(value = 1, message = "Container quantity must be at least 1")
    private Integer containerQuantity;

    @DecimalMin(value = "0.0", message = "Total weight must be non-negative")
    private BigDecimal totalWeight;

    @DecimalMin(value = "0.0", message = "Total volume must be non-negative")
    private BigDecimal totalVolume;

    @Size(max = 500, message = "Cargo description must be less than 500 characters")
    private String cargoDescription;

    @DecimalMin(value = "0.0", message = "Agreed freight rate must be non-negative")
    private BigDecimal agreedFreightRate;

    private String agreedCurrency;

    private String notes;
}
