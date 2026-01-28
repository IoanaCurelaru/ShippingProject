package com.shipping.erp.controller;

import com.shipping.erp.dto.CustomerDTO;
import com.shipping.erp.entity.Customer;
import com.shipping.erp.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management APIs")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "Get all customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers by keyword")
    public ResponseEntity<List<Customer>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(customerService.search(keyword));
    }

    @GetMapping("/country/{country}")
    @Operation(summary = "Get customers by country")
    public ResponseEntity<List<Customer>> getByCountry(@PathVariable String country) {
        return ResponseEntity.ok(customerService.findByCountry(country));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get customers by status")
    public ResponseEntity<List<Customer>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(customerService.findByStatus(status));
    }

    @GetMapping("/{id}/credit-status")
    @Operation(summary = "Get customer credit status")
    public ResponseEntity<Map<String, Object>> getCreditStatus(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("customerId", id);
        result.put("creditStatus", customerService.getCreditStatus(id));
        result.put("balance", customerService.getCustomerBalance(id));
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "Create a new customer")
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody CustomerDTO dto) {
        return new ResponseEntity<>(customerService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing customer")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerDTO dto) {
        return ResponseEntity.ok(customerService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a customer")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable Long id) {
        customerService.updateStatus(id, "inactive");
        return ResponseEntity.noContent().build();
    }
}
