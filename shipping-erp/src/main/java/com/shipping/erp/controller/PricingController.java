package com.shipping.erp.controller;

import com.shipping.erp.dto.PricingDTO;
import com.shipping.erp.entity.Pricing;
import com.shipping.erp.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/pricing")
@RequiredArgsConstructor
@Tag(name = "Pricing", description = "Pricing management APIs")
public class PricingController {

    private final PricingService pricingService;

    @GetMapping
    @Operation(summary = "Get all pricing entries")
    public ResponseEntity<List<Pricing>> getAllPricing() {
        return ResponseEntity.ok(pricingService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pricing by ID")
    public ResponseEntity<Pricing> getPricingById(@PathVariable Long id) {
        return ResponseEntity.ok(pricingService.findById(id));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active pricing entries")
    public ResponseEntity<List<Pricing>> getActivePricing() {
        return ResponseEntity.ok(pricingService.findActivePricing());
    }

    @GetMapping("/route")
    @Operation(summary = "Get pricing by route")
    public ResponseEntity<List<Pricing>> getByRoute(
            @RequestParam String originPort,
            @RequestParam String destinationPort) {
        return ResponseEntity.ok(pricingService.findByRoute(originPort, destinationPort));
    }

    @GetMapping("/route/active")
    @Operation(summary = "Get active pricing by route for a specific date")
    public ResponseEntity<List<Pricing>> getActiveByRoute(
            @RequestParam String originPort,
            @RequestParam String destinationPort,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(pricingService.findActiveByRoute(originPort, destinationPort, date));
    }

    @GetMapping("/carrier/{carrier}")
    @Operation(summary = "Get pricing by carrier")
    public ResponseEntity<List<Pricing>> getByCarrier(@PathVariable String carrier) {
        return ResponseEntity.ok(pricingService.findByCarrier(carrier));
    }

    @GetMapping("/container-type/{containerType}")
    @Operation(summary = "Get pricing by container type")
    public ResponseEntity<List<Pricing>> getByContainerType(@PathVariable String containerType) {
        return ResponseEntity.ok(pricingService.findByContainerType(containerType));
    }

    @PostMapping
    @Operation(summary = "Create a new pricing entry")
    public ResponseEntity<Pricing> createPricing(@Valid @RequestBody PricingDTO dto) {
        return new ResponseEntity<>(pricingService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing pricing entry")
    public ResponseEntity<Pricing> updatePricing(@PathVariable Long id, @Valid @RequestBody PricingDTO dto) {
        return ResponseEntity.ok(pricingService.update(id, dto));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a pricing entry")
    public ResponseEntity<Void> deactivatePricing(@PathVariable Long id) {
        pricingService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a pricing entry")
    public ResponseEntity<Void> deletePricing(@PathVariable Long id) {
        pricingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
