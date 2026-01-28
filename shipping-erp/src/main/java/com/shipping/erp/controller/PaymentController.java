package com.shipping.erp.controller;

import com.shipping.erp.dto.PaymentDTO;
import com.shipping.erp.entity.Payment;
import com.shipping.erp.service.PaymentService;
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
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment management APIs")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @Operation(summary = "Get all payments")
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.findById(id));
    }

    @GetMapping("/invoice/{invoiceId}")
    @Operation(summary = "Get payments by invoice ID")
    public ResponseEntity<List<Payment>> getByInvoiceId(@PathVariable Long invoiceId) {
        return ResponseEntity.ok(paymentService.findByInvoiceId(invoiceId));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get payments by customer ID")
    public ResponseEntity<List<Payment>> getByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(paymentService.findByCustomerId(customerId));
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get payments by date range")
    public ResponseEntity<List<Payment>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(paymentService.findByDateRange(start, end));
    }

    @GetMapping("/total")
    @Operation(summary = "Get total payments for a period")
    public ResponseEntity<Map<String, BigDecimal>> getTotalPayments(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        BigDecimal total = paymentService.getTotalPaymentsForPeriod(start, end);
        return ResponseEntity.ok(Map.of("totalPayments", total));
    }

    @GetMapping("/stats/by-method")
    @Operation(summary = "Get payment statistics by method")
    public ResponseEntity<List<Object[]>> getPaymentStatsByMethod() {
        return ResponseEntity.ok(paymentService.getPaymentStatsByMethod());
    }

    @PostMapping
    @Operation(summary = "Record a new payment")
    public ResponseEntity<Payment> recordPayment(@Valid @RequestBody PaymentDTO dto) {
        return new ResponseEntity<>(paymentService.recordPayment(dto), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a payment")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
