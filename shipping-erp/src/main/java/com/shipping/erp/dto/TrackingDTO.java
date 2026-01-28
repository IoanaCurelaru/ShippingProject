package com.shipping.erp.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingDTO {

    private Long trackingId;

    @NotNull(message = "Shipment ID is required")
    private Long shipmentId;

    private LocalDateTime eventDate;

    @NotBlank(message = "Event type is required")
    @Size(max = 20, message = "Event type must be less than 20 characters")
    private String eventType;

    @Size(max = 200, message = "Location must be less than 200 characters")
    private String location;

    private String description;
}
