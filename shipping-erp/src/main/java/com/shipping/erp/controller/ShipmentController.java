package com.shipping.erp.controller;

import com.shipping.erp.dto.ShipmentDTO;
import com.shipping.erp.entity.Shipment;
import com.shipping.erp.entity.Tracking;
import com.shipping.erp.service.ShipmentService;
import com.shipping.erp.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/shipments")
@RequiredArgsConstructor
@Tag(name = "Shipments", description = "Shipment management APIs")
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final TrackingService trackingService;

    @GetMapping
    @Operation(summary = "Get all shipments")
    public ResponseEntity<List<Shipment>> getAllShipments() {
        return ResponseEntity.ok(shipmentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get shipment by ID")
    public ResponseEntity<Shipment> getShipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(shipmentService.findById(id));
    }

    @GetMapping("/number/{shipmentNumber}")
    @Operation(summary = "Get shipment by shipment number")
    public ResponseEntity<Shipment> getByShipmentNumber(@PathVariable String shipmentNumber) {
        return ResponseEntity.ok(shipmentService.findByShipmentNumber(shipmentNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get shipments by customer ID")
    public ResponseEntity<List<Shipment>> getByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(shipmentService.findByCustomerId(customerId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get shipments by status")
    public ResponseEntity<List<Shipment>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(shipmentService.findByStatus(status));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active shipments")
    public ResponseEntity<List<Shipment>> getActiveShipments() {
        return ResponseEntity.ok(shipmentService.findActiveShipments());
    }

    @GetMapping("/in-transit")
    @Operation(summary = "Get all in-transit shipments")
    public ResponseEntity<List<Shipment>> getInTransitShipments() {
        return ResponseEntity.ok(shipmentService.findInTransitShipments());
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get shipments by departure date range")
    public ResponseEntity<List<Shipment>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(shipmentService.findByDepartureDateRange(start, end));
    }

    @GetMapping("/{id}/profit")
    @Operation(summary = "Calculate profit for a shipment")
    public ResponseEntity<Map<String, BigDecimal>> getShipmentProfit(@PathVariable Long id) {
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("profit", shipmentService.calculateProfit(id));
        result.put("profitMargin", shipmentService.calculateProfitMargin(id));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/tracking")
    @Operation(summary = "Get tracking history for a shipment")
    public ResponseEntity<List<Tracking>> getTrackingHistory(@PathVariable Long id) {
        return ResponseEntity.ok(trackingService.findByShipmentId(id));
    }

    @PostMapping
    @Operation(summary = "Create a new shipment")
    public ResponseEntity<Shipment> createShipment(@Valid @RequestBody ShipmentDTO dto) {
        return new ResponseEntity<>(shipmentService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing shipment")
    public ResponseEntity<Shipment> updateShipment(@PathVariable Long id, @Valid @RequestBody ShipmentDTO dto) {
        return ResponseEntity.ok(shipmentService.update(id, dto));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update shipment status")
    public ResponseEntity<Shipment> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(shipmentService.updateStatus(id, status, location, description));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a shipment")
    public ResponseEntity<Void> deleteShipment(@PathVariable Long id) {
        shipmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
