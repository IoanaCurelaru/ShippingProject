package com.shipping.erp.service;

import com.shipping.erp.dto.CostDTO;
import com.shipping.erp.entity.Cost;
import com.shipping.erp.entity.Shipment;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.CostRepository;
import com.shipping.erp.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CostService {

    private final CostRepository costRepository;
    private final ShipmentRepository shipmentRepository;

    public List<Cost> findAll() {
        return costRepository.findAll();
    }

    public Cost findById(Long id) {
        return costRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cost not found with id: " + id));
    }

    public List<Cost> findByShipmentId(Long shipmentId) {
        return costRepository.findByShipmentShipmentId(shipmentId);
    }

    public List<Cost> findByCostType(String costType) {
        return costRepository.findByCostType(costType);
    }

    public List<Cost> findByPaymentStatus(String paymentStatus) {
        return costRepository.findByPaymentStatus(paymentStatus);
    }

    public BigDecimal getTotalCostsForShipment(Long shipmentId) {
        BigDecimal total = costRepository.getTotalCostsForShipment(shipmentId);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalCostsForPeriod(LocalDate start, LocalDate end) {
        // Sum costs from all costs in the period
        return costRepository.findAll().stream()
                .filter(c -> c.getCostDate() != null
                        && !c.getCostDate().isBefore(start)
                        && !c.getCostDate().isAfter(end))
                .map(c -> c.getAmountEur() != null ? c.getAmountEur() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Cost create(CostDTO dto) {
        Shipment shipment = shipmentRepository.findById(dto.getShipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cost amount must be positive");
        }

        Cost cost = Cost.builder()
                .shipment(shipment)
                .costCategory(dto.getCostCategory())
                .costType(dto.getCostType())
                .costDate(dto.getCostDate() != null ? dto.getCostDate() : LocalDate.now())
                .amount(dto.getAmount())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "EUR")
                .exchangeRate(dto.getExchangeRate() != null ? dto.getExchangeRate() : BigDecimal.ONE)
                .supplierName(dto.getVendor())
                .costDescription(dto.getDescription())
                .supplierInvoiceNumber(dto.getInvoiceNumber())
                .build();

        return costRepository.save(cost);
    }

    @Transactional
    public Cost update(Long id, CostDTO dto) {
        Cost cost = findById(id);

        if (dto.getCostCategory() != null) {
            cost.setCostCategory(dto.getCostCategory());
        }
        if (dto.getCostType() != null) {
            cost.setCostType(dto.getCostType());
        }
        if (dto.getCostDate() != null) {
            cost.setCostDate(dto.getCostDate());
        }
        if (dto.getAmount() != null) {
            if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Cost amount must be positive");
            }
            cost.setAmount(dto.getAmount());
        }
        if (dto.getCurrency() != null) {
            cost.setCurrency(dto.getCurrency());
        }
        if (dto.getExchangeRate() != null) {
            cost.setExchangeRate(dto.getExchangeRate());
        }
        if (dto.getVendor() != null) {
            cost.setSupplierName(dto.getVendor());
        }
        if (dto.getDescription() != null) {
            cost.setCostDescription(dto.getDescription());
        }
        if (dto.getInvoiceNumber() != null) {
            cost.setSupplierInvoiceNumber(dto.getInvoiceNumber());
        }

        return costRepository.save(cost);
    }

    @Transactional
    public void delete(Long id) {
        Cost cost = findById(id);
        costRepository.delete(cost);
    }

    public List<Object[]> getCostStatsByType() {
        return costRepository.getCostsByType();
    }
}
