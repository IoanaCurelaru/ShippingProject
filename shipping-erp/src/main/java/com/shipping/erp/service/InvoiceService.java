package com.shipping.erp.service;

import com.shipping.erp.dto.InvoiceDTO;
import com.shipping.erp.entity.Customer;
import com.shipping.erp.entity.Invoice;
import com.shipping.erp.entity.Shipment;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.CustomerRepository;
import com.shipping.erp.repository.InvoiceRepository;
import com.shipping.erp.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;

    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
    }

    public Invoice findByInvoiceNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with number: " + invoiceNumber));
    }

    public List<Invoice> findByStatus(String status) {
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> findOpenInvoices() {
        return invoiceRepository.findOpenInvoices();
    }

    public List<Invoice> findOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices();
    }

    public List<Invoice> findByCustomerId(Long customerId) {
        return invoiceRepository.findByCustomerCustomerId(customerId);
    }

    public List<Invoice> findByShipmentId(Long shipmentId) {
        return invoiceRepository.findByShipmentShipmentId(shipmentId)
                .map(List::of)
                .orElse(List.of());
    }

    public List<Invoice> findByDateRange(LocalDate start, LocalDate end) {
        return invoiceRepository.findByInvoiceDateBetween(start, end);
    }

    public BigDecimal getTotalReceivables() {
        BigDecimal total = invoiceRepository.getTotalReceivables();
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalReceivablesForCustomer(Long customerId) {
        return invoiceRepository.findByCustomerCustomerId(customerId).stream()
                .filter(i -> !"paid".equals(i.getStatus()) && !"cancelled".equals(i.getStatus()))
                .map(i -> i.getBalanceDue() != null ? i.getBalanceDue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalRevenueForPeriod(LocalDate start, LocalDate end) {
        BigDecimal total = invoiceRepository.getTotalRevenueForPeriod(start, end);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public Invoice generateFromShipment(Long shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (invoiceRepository.findByShipmentShipmentId(shipmentId).isPresent()) {
            throw new IllegalStateException("Invoice already exists for this shipment");
        }

        Customer customer = shipment.getCustomer();
        String invoiceNumber = generateInvoiceNumber();

        BigDecimal subtotal = shipment.getAgreedFreightRate() != null
                ? shipment.getAgreedFreightRate()
                : BigDecimal.ZERO;

        BigDecimal discountPercent = customer.getDiscountPercent() != null
                ? customer.getDiscountPercent()
                : BigDecimal.ZERO;

        int paymentTerms = customer.getPaymentTerms() != null ? customer.getPaymentTerms() : 30;

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .invoiceSeries("FV")
                .shipment(shipment)
                .customer(customer)
                .invoiceDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(paymentTerms))
                .subtotal(subtotal)
                .discountPercent(discountPercent)
                .taxRate(new BigDecimal("19.00"))
                .status("issued")
                .paidAmount(BigDecimal.ZERO)
                .currency(shipment.getAgreedCurrency() != null ? shipment.getAgreedCurrency() : "EUR")
                .build();

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice create(InvoiceDTO dto) {
        Shipment shipment = shipmentRepository.findById(dto.getShipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        String invoiceNumber = dto.getInvoiceNumber() != null ? dto.getInvoiceNumber() : generateInvoiceNumber();

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .invoiceSeries(dto.getInvoiceSeries() != null ? dto.getInvoiceSeries() : "FV")
                .shipment(shipment)
                .customer(customer)
                .invoiceDate(dto.getInvoiceDate() != null ? dto.getInvoiceDate() : LocalDate.now())
                .dueDate(dto.getDueDate())
                .subtotal(dto.getSubtotal())
                .discountPercent(dto.getDiscountPercent() != null ? dto.getDiscountPercent() : BigDecimal.ZERO)
                .taxRate(dto.getTaxRate() != null ? dto.getTaxRate() : new BigDecimal("19.00"))
                .status("draft")
                .paidAmount(BigDecimal.ZERO)
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "EUR")
                .notes(dto.getNotes())
                .build();

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice update(Long id, InvoiceDTO dto) {
        Invoice invoice = findById(id);

        if (dto.getDueDate() != null) invoice.setDueDate(dto.getDueDate());
        if (dto.getSubtotal() != null) invoice.setSubtotal(dto.getSubtotal());
        if (dto.getDiscountPercent() != null) invoice.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getTaxRate() != null) invoice.setTaxRate(dto.getTaxRate());
        if (dto.getCurrency() != null) invoice.setCurrency(dto.getCurrency());
        if (dto.getNotes() != null) invoice.setNotes(dto.getNotes());
        if (dto.getStatus() != null) invoice.setStatus(dto.getStatus());

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice updateStatus(Long id, String status) {
        Invoice invoice = findById(id);
        invoice.setStatus(status);
        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice addPayment(Long id, BigDecimal amount) {
        Invoice invoice = findById(id);

        BigDecimal newPaidAmount = invoice.getPaidAmount().add(amount);
        invoice.setPaidAmount(newPaidAmount);

        if (newPaidAmount.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus("paid");
        } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus("partially_paid");
        }

        invoice.setBalanceDue(invoice.getTotalAmount().subtract(newPaidAmount));

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public int markOverdueInvoices() {
        List<Invoice> overdueInvoices = invoiceRepository.findOverdueInvoices();
        int count = 0;
        for (Invoice invoice : overdueInvoices) {
            if (!"overdue".equals(invoice.getStatus())) {
                invoice.setStatus("overdue");
                invoiceRepository.save(invoice);
                count++;
            }
        }
        return count;
    }

    @Transactional
    public void delete(Long id) {
        Invoice invoice = findById(id);
        invoiceRepository.delete(invoice);
    }

    private String generateInvoiceNumber() {
        String prefix = "FV-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long count = invoiceRepository.count() + 1;
        return prefix + String.format("%04d", count);
    }
}
