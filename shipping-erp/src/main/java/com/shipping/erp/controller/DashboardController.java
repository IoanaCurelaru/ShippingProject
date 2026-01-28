package com.shipping.erp.controller;

import com.shipping.erp.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard and reporting APIs")
public class DashboardController {

    private final CustomerService customerService;
    private final ShipmentService shipmentService;
    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final CostService costService;

    @GetMapping("/summary")
    @Operation(summary = "Get overall dashboard summary")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalCustomers", customerService.findAll().size());
        summary.put("activeCustomers", customerService.findByStatus("active").size());
        summary.put("totalShipments", shipmentService.findAll().size());
        summary.put("inTransitShipments", shipmentService.findInTransitShipments().size());
        summary.put("activeShipments", shipmentService.findActiveShipments().size());
        summary.put("overdueInvoices", invoiceService.findOverdueInvoices().size());

        return ResponseEntity.ok(summary);
    }

    @GetMapping("/financial-summary")
    @Operation(summary = "Get financial summary for a period")
    public ResponseEntity<Map<String, BigDecimal>> getFinancialSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        Map<String, BigDecimal> summary = new HashMap<>();

        BigDecimal revenue = invoiceService.getTotalRevenueForPeriod(start, end);
        BigDecimal payments = paymentService.getTotalPaymentsForPeriod(start, end);
        BigDecimal costs = costService.getTotalCostsForPeriod(start, end);
        BigDecimal grossProfit = revenue.subtract(costs);

        summary.put("totalRevenue", revenue);
        summary.put("totalPaymentsReceived", payments);
        summary.put("totalCosts", costs);
        summary.put("grossProfit", grossProfit);

        return ResponseEntity.ok(summary);
    }

    @GetMapping("/shipment-stats")
    @Operation(summary = "Get shipment statistics by status")
    public ResponseEntity<Map<String, Integer>> getShipmentStats() {
        Map<String, Integer> stats = new HashMap<>();

        stats.put("booked", shipmentService.findByStatus("booked").size());
        stats.put("loaded", shipmentService.findByStatus("loaded").size());
        stats.put("in_transit", shipmentService.findByStatus("in_transit").size());
        stats.put("arrived", shipmentService.findByStatus("arrived").size());
        stats.put("delivered", shipmentService.findByStatus("delivered").size());
        stats.put("cancelled", shipmentService.findByStatus("cancelled").size());

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/invoice-stats")
    @Operation(summary = "Get invoice statistics by status")
    public ResponseEntity<Map<String, Integer>> getInvoiceStats() {
        Map<String, Integer> stats = new HashMap<>();

        stats.put("draft", invoiceService.findByStatus("draft").size());
        stats.put("issued", invoiceService.findByStatus("issued").size());
        stats.put("sent", invoiceService.findByStatus("sent").size());
        stats.put("paid", invoiceService.findByStatus("paid").size());
        stats.put("partially_paid", invoiceService.findByStatus("partially_paid").size());
        stats.put("overdue", invoiceService.findByStatus("overdue").size());
        stats.put("cancelled", invoiceService.findByStatus("cancelled").size());

        return ResponseEntity.ok(stats);
    }
}
