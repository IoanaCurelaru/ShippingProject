package com.shipping.erp.repository;

import com.shipping.erp.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    Optional<Invoice> findByShipmentShipmentId(Long shipmentId);

    List<Invoice> findByCustomerCustomerId(Long customerId);

    List<Invoice> findByStatus(String status);

    @Query("SELECT i FROM Invoice i WHERE i.status NOT IN ('paid', 'cancelled') ORDER BY i.dueDate")
    List<Invoice> findOpenInvoices();

    @Query("SELECT i FROM Invoice i WHERE i.dueDate < CURRENT_DATE AND i.status IN ('issued', 'sent', 'partially_paid')")
    List<Invoice> findOverdueInvoices();

    @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate")
    List<Invoice> findByInvoiceDateBetween(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(i.balanceDue) FROM Invoice i WHERE i.status NOT IN ('paid', 'cancelled')")
    BigDecimal getTotalReceivables();

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate AND i.status != 'cancelled'")
    BigDecimal getTotalRevenueForPeriod(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

}
