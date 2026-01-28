package com.shipping.erp.service;

import com.shipping.erp.dto.CustomerDTO;
import com.shipping.erp.entity.Customer;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.CustomerRepository;
import com.shipping.erp.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    public Customer findByEmail(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
    }

    public List<Customer> findByStatus(String status) {
        return customerRepository.findByStatus(status);
    }

    public List<Customer> findByCountry(String country) {
        return customerRepository.findByCountry(country);
    }

    public List<Customer> findActiveCustomers() {
        return customerRepository.findAllActiveCustomers();
    }

    public List<Customer> search(String keyword) {
        return customerRepository.searchByKeyword(keyword);
    }

    @Transactional
    public Customer create(CustomerDTO dto) {
        Customer customer = Customer.builder()
                .companyName(dto.getCompanyName())
                .contactPerson(dto.getContactPerson())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .country(dto.getCountry())
                .taxCode(dto.getTaxCode())
                .creditLimit(dto.getCreditLimit() != null ? dto.getCreditLimit() : BigDecimal.ZERO)
                .paymentTerms(dto.getPaymentTerms() != null ? dto.getPaymentTerms() : 30)
                .discountPercent(dto.getDiscountPercent() != null ? dto.getDiscountPercent() : BigDecimal.ZERO)
                .status("active")
                .website(dto.getWebsite())
                .build();

        return customerRepository.save(customer);
    }

    @Transactional
    public Customer update(Long id, CustomerDTO dto) {
        Customer customer = findById(id);

        if (dto.getCompanyName() != null) customer.setCompanyName(dto.getCompanyName());
        if (dto.getContactPerson() != null) customer.setContactPerson(dto.getContactPerson());
        if (dto.getEmail() != null) customer.setEmail(dto.getEmail());
        if (dto.getPhone() != null) customer.setPhone(dto.getPhone());
        if (dto.getAddress() != null) customer.setAddress(dto.getAddress());
        if (dto.getCountry() != null) customer.setCountry(dto.getCountry());
        if (dto.getTaxCode() != null) customer.setTaxCode(dto.getTaxCode());
        if (dto.getCreditLimit() != null) customer.setCreditLimit(dto.getCreditLimit());
        if (dto.getPaymentTerms() != null) customer.setPaymentTerms(dto.getPaymentTerms());
        if (dto.getDiscountPercent() != null) customer.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getStatus() != null) customer.setStatus(dto.getStatus());
        if (dto.getWebsite() != null) customer.setWebsite(dto.getWebsite());

        return customerRepository.save(customer);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }

    @Transactional
    public Customer updateStatus(Long id, String status) {
        Customer customer = findById(id);
        customer.setStatus(status);
        return customerRepository.save(customer);
    }

    public BigDecimal getCustomerBalance(Long customerId) {
        return invoiceRepository.findByCustomerCustomerId(customerId).stream()
                .filter(i -> !"paid".equals(i.getStatus()) && !"cancelled".equals(i.getStatus()))
                .map(i -> i.getBalanceDue() != null ? i.getBalanceDue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getCreditStatus(Long customerId) {
        Customer customer = findById(customerId);
        BigDecimal balance = getCustomerBalance(customerId);
        BigDecimal creditLimit = customer.getCreditLimit();

        if (creditLimit == null || creditLimit.compareTo(BigDecimal.ZERO) == 0) {
            return "NO_CREDIT_LIMIT";
        }

        BigDecimal utilization = balance.divide(creditLimit, 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        if (utilization.compareTo(new BigDecimal("100")) >= 0) return "BLOCKED";
        if (utilization.compareTo(new BigDecimal("80")) >= 0) return "WARNING";
        if (utilization.compareTo(new BigDecimal("50")) >= 0) return "MODERATE";
        return "GOOD";
    }
}
