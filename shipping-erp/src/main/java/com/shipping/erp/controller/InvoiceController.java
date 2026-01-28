package com.shipping.erp.controller;

import com.shipping.erp.dto.InvoiceDTO;
import com.shipping.erp.entity.Invoice;
import com.shipping.erp.service.InvoiceService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoices", description = "Invoice management APIs")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    @Operation(summary = "Get all invoices")
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get invoice by ID")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.findById(id));
    }

    @GetMapping("/number/{invoiceNumber}")
    @Operation(summary = "Get invoice by invoice number")
    public ResponseEntity<Invoice> getByInvoiceNumber(@PathVariable String invoiceNumber) {
        return ResponseEntity.ok(invoiceService.findByInvoiceNumber(invoiceNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get invoices by customer ID")
    public ResponseEntity<List<Invoice>> getByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(invoiceService.findByCustomerId(customerId));
    }

    @GetMapping("/shipment/{shipmentId}")
    @Operation(summary = "Get invoices by shipment ID")
    public ResponseEntity<List<Invoice>> getByShipmentId(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(invoiceService.findByShipmentId(shipmentId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get invoices by status")
    public ResponseEntity<List<Invoice>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(invoiceService.findByStatus(status));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue invoices")
    public ResponseEntity<List<Invoice>> getOverdueInvoices() {
        return ResponseEntity.ok(invoiceService.findOverdueInvoices());
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get invoices by date range")
    public ResponseEntity<List<Invoice>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(invoiceService.findByDateRange(start, end));
    }

    @GetMapping("/customer/{customerId}/receivables")
    @Operation(summary = "Get total receivables for a customer")
    public ResponseEntity<Map<String, BigDecimal>> getCustomerReceivables(@PathVariable Long customerId) {
        BigDecimal total = invoiceService.getTotalReceivablesForCustomer(customerId);
        return ResponseEntity.ok(Map.of("totalReceivables", total));
    }

    @GetMapping("/revenue")
    @Operation(summary = "Get total revenue for a period")
    public ResponseEntity<Map<String, BigDecimal>> getRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        BigDecimal revenue = invoiceService.getTotalRevenueForPeriod(start, end);
        return ResponseEntity.ok(Map.of("totalRevenue", revenue));
    }

    @PostMapping
    @Operation(summary = "Create a new invoice")
    public ResponseEntity<Invoice> createInvoice(@Valid @RequestBody InvoiceDTO dto) {
        return new ResponseEntity<>(invoiceService.create(dto), HttpStatus.CREATED);
    }

    @PostMapping("/generate/{shipmentId}")
    @Operation(summary = "Generate invoice from shipment")
    public ResponseEntity<Invoice> generateFromShipment(@PathVariable Long shipmentId) {
        return new ResponseEntity<>(invoiceService.generateFromShipment(shipmentId), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing invoice")
    public ResponseEntity<Invoice> updateInvoice(@PathVariable Long id, @Valid @RequestBody InvoiceDTO dto) {
        return ResponseEntity.ok(invoiceService.update(id, dto));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update invoice status")
    public ResponseEntity<Invoice> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(invoiceService.updateStatus(id, status));
    }

    @PostMapping("/mark-overdue")
    @Operation(summary = "Mark all overdue invoices")
    public ResponseEntity<Map<String, Integer>> markOverdueInvoices() {
        int count = invoiceService.markOverdueInvoices();
        return ResponseEntity.ok(Map.of("markedOverdue", count));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an invoice")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
