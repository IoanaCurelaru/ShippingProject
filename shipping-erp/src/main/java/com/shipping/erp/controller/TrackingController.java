package com.shipping.erp.controller;

import com.shipping.erp.dto.TrackingDTO;
import com.shipping.erp.entity.Tracking;
import com.shipping.erp.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Shipment tracking management APIs")
public class TrackingController {

    private final TrackingService trackingService;

    @GetMapping
    @Operation(summary = "Get all tracking events")
    public ResponseEntity<List<Tracking>> getAllTrackingEvents() {
        return ResponseEntity.ok(trackingService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tracking event by ID")
    public ResponseEntity<Tracking> getTrackingById(@PathVariable Long id) {
        return ResponseEntity.ok(trackingService.findById(id));
    }

    @GetMapping("/shipment/{shipmentId}")
    @Operation(summary = "Get tracking events by shipment ID")
    public ResponseEntity<List<Tracking>> getByShipmentId(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(trackingService.findByShipmentId(shipmentId));
    }

    @GetMapping("/shipment/{shipmentId}/latest")
    @Operation(summary = "Get latest tracking event for a shipment")
    public ResponseEntity<Tracking> getLatestEvent(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(trackingService.getLatestEvent(shipmentId));
    }

    @GetMapping("/shipment/{shipmentId}/count")
    @Operation(summary = "Get count of tracking events for a shipment")
    public ResponseEntity<Map<String, Long>> getEventCount(@PathVariable Long shipmentId) {
        long count = trackingService.countEventsByShipment(shipmentId);
        return ResponseEntity.ok(Map.of("eventCount", count));
    }

    @GetMapping("/event-type/{eventType}")
    @Operation(summary = "Get tracking events by event type")
    public ResponseEntity<List<Tracking>> getByEventType(@PathVariable String eventType) {
        return ResponseEntity.ok(trackingService.findByEventType(eventType));
    }

    @GetMapping("/location")
    @Operation(summary = "Get tracking events by location")
    public ResponseEntity<List<Tracking>> getByLocation(@RequestParam String location) {
        return ResponseEntity.ok(trackingService.findByLocation(location));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get tracking events by date range")
    public ResponseEntity<List<Tracking>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(trackingService.findByDateRange(start, end));
    }

    @PostMapping
    @Operation(summary = "Create a new tracking event")
    public ResponseEntity<Tracking> createTrackingEvent(@Valid @RequestBody TrackingDTO dto) {
        return new ResponseEntity<>(trackingService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing tracking event")
    public ResponseEntity<Tracking> updateTrackingEvent(@PathVariable Long id, @Valid @RequestBody TrackingDTO dto) {
        return ResponseEntity.ok(trackingService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a tracking event")
    public ResponseEntity<Void> deleteTrackingEvent(@PathVariable Long id) {
        trackingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
