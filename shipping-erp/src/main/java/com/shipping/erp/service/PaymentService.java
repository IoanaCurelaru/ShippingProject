package com.shipping.erp.service;

import com.shipping.erp.dto.PaymentDTO;
import com.shipping.erp.entity.Customer;
import com.shipping.erp.entity.Invoice;
import com.shipping.erp.entity.Payment;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.CustomerRepository;
import com.shipping.erp.repository.InvoiceRepository;
import com.shipping.erp.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceService invoiceService;

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public Payment findById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
    }

    public List<Payment> findByInvoiceId(Long invoiceId) {
        return paymentRepository.findByInvoiceInvoiceId(invoiceId);
    }

    public List<Payment> findByCustomerId(Long customerId) {
        return paymentRepository.findByCustomerCustomerId(customerId);
    }

    public List<Payment> findByDateRange(LocalDate start, LocalDate end) {
        return paymentRepository.findByPaymentDateBetween(start, end);
    }

    public BigDecimal getTotalPaymentsForPeriod(LocalDate start, LocalDate end) {
        BigDecimal total = paymentRepository.getTotalPaymentsForPeriod(start, end);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public Payment recordPayment(PaymentDTO dto) {
        Invoice invoice = invoiceRepository.findById(dto.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

        Customer customer = invoice.getCustomer();

        // Validate payment amount
        if (dto.getPaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        Payment payment = Payment.builder()
                .invoice(invoice)
                .customer(customer)
                .paymentDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now())
                .paymentAmount(dto.getPaymentAmount())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "EUR")
                .paymentMethod(dto.getPaymentMethod())
                .transactionReference(dto.getTransactionReference())
                .bankName(dto.getBankName())
                .bankAccount(dto.getBankAccount())
                .referenceCode(dto.getReferenceCode())
                .createdBy(dto.getCreatedBy())
                .build();

        payment = paymentRepository.save(payment);

        // Update invoice paid amount
        invoiceService.addPayment(invoice.getInvoiceId(), dto.getPaymentAmount());

        return payment;
    }

    @Transactional
    public void delete(Long id) {
        Payment payment = findById(id);
        paymentRepository.delete(payment);
    }

    public List<Object[]> getPaymentStatsByMethod() {
        return paymentRepository.getPaymentStatsByMethod();
    }
}
