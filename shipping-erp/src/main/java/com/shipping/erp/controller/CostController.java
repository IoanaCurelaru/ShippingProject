package com.shipping.erp.controller;

import com.shipping.erp.dto.CostDTO;
import com.shipping.erp.entity.Cost;
import com.shipping.erp.service.CostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/costs")
@RequiredArgsConstructor
@Tag(name = "Costs", description = "Cost management APIs")
public class CostController {

    private final CostService costService;

    @GetMapping
    @Operation(summary = "Get all costs")
    public ResponseEntity<List<Cost>> getAllCosts() {
        return ResponseEntity.ok(costService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get cost by ID")
    public ResponseEntity<Cost> getCostById(@PathVariable Long id) {
        return ResponseEntity.ok(costService.findById(id));
    }

    @GetMapping("/shipment/{shipmentId}")
    @Operation(summary = "Get costs by shipment ID")
    public ResponseEntity<List<Cost>> getByShipmentId(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(costService.findByShipmentId(shipmentId));
    }

    @GetMapping("/shipment/{shipmentId}/total")
    @Operation(summary = "Get total costs for a shipment")
    public ResponseEntity<Map<String, BigDecimal>> getTotalCostsForShipment(@PathVariable Long shipmentId) {
        BigDecimal total = costService.getTotalCostsForShipment(shipmentId);
        return ResponseEntity.ok(Map.of("totalCosts", total));
    }

    @GetMapping("/type/{costType}")
    @Operation(summary = "Get costs by type")
    public ResponseEntity<List<Cost>> getByCostType(@PathVariable String costType) {
        return ResponseEntity.ok(costService.findByCostType(costType));
    }

    @GetMapping("/payment-status/{status}")
    @Operation(summary = "Get costs by payment status")
    public ResponseEntity<List<Cost>> getByPaymentStatus(@PathVariable String status) {
        return ResponseEntity.ok(costService.findByPaymentStatus(status));
    }

    @GetMapping("/stats/by-type")
    @Operation(summary = "Get cost statistics by type")
    public ResponseEntity<List<Object[]>> getCostStatsByType() {
        return ResponseEntity.ok(costService.getCostStatsByType());
    }

    @PostMapping
    @Operation(summary = "Create a new cost")
    public ResponseEntity<Cost> createCost(@Valid @RequestBody CostDTO dto) {
        return new ResponseEntity<>(costService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing cost")
    public ResponseEntity<Cost> updateCost(@PathVariable Long id, @Valid @RequestBody CostDTO dto) {
        return ResponseEntity.ok(costService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a cost")
    public ResponseEntity<Void> deleteCost(@PathVariable Long id) {
        costService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
