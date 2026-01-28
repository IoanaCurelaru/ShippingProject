package com.shipping.erp.service;

import com.shipping.erp.dto.PricingDTO;
import com.shipping.erp.entity.Pricing;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PricingService {

    private final PricingRepository pricingRepository;

    public List<Pricing> findAll() {
        return pricingRepository.findAll();
    }

    public Pricing findById(Long id) {
        return pricingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pricing not found with id: " + id));
    }

    public List<Pricing> findByRoute(String originPort, String destinationPort) {
        return pricingRepository.findByRoute(originPort, destinationPort);
    }

    public List<Pricing> findActiveByRoute(String originPort, String destinationPort, LocalDate date) {
        // Use the existing route query which already filters by active and current date
        return pricingRepository.findByRoute(originPort, destinationPort);
    }

    public List<Pricing> findByCarrier(String carrier) {
        return pricingRepository.findByCarrier(carrier);
    }

    public List<Pricing> findByContainerType(String containerType) {
        return pricingRepository.findByContainerType(containerType);
    }

    public List<Pricing> findActivePricing() {
        return pricingRepository.findActivePricing();
    }

    @Transactional
    public Pricing create(PricingDTO dto) {
        Pricing pricing = Pricing.builder()
                .originPort(dto.getOriginPort())
                .destinationPort(dto.getDestinationPort())
                .containerType(dto.getContainerType())
                .baseRate(dto.getBaseRate())
                .fuelSurcharge(dto.getFuelSurcharge())
                .peakSeasonSurcharge(dto.getPeakSeasonSurcharge())
                .securitySurcharge(dto.getSecuritySurcharge())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "USD")
                .validFrom(dto.getValidFrom())
                .validTo(dto.getValidTo())
                .carrier(dto.getCarrier())
                .transitTime(dto.getTransitTime())
                .frequency(dto.getFrequency())
                .status(dto.getStatus() != null ? dto.getStatus() : "active")
                .build();

        return pricingRepository.save(pricing);
    }

    @Transactional
    public Pricing update(Long id, PricingDTO dto) {
        Pricing pricing = findById(id);

        if (dto.getOriginPort() != null) pricing.setOriginPort(dto.getOriginPort());
        if (dto.getDestinationPort() != null) pricing.setDestinationPort(dto.getDestinationPort());
        if (dto.getContainerType() != null) pricing.setContainerType(dto.getContainerType());
        if (dto.getBaseRate() != null) pricing.setBaseRate(dto.getBaseRate());
        if (dto.getFuelSurcharge() != null) pricing.setFuelSurcharge(dto.getFuelSurcharge());
        if (dto.getPeakSeasonSurcharge() != null) pricing.setPeakSeasonSurcharge(dto.getPeakSeasonSurcharge());
        if (dto.getSecuritySurcharge() != null) pricing.setSecuritySurcharge(dto.getSecuritySurcharge());
        if (dto.getCurrency() != null) pricing.setCurrency(dto.getCurrency());
        if (dto.getValidFrom() != null) pricing.setValidFrom(dto.getValidFrom());
        if (dto.getValidTo() != null) pricing.setValidTo(dto.getValidTo());
        if (dto.getCarrier() != null) pricing.setCarrier(dto.getCarrier());
        if (dto.getTransitTime() != null) pricing.setTransitTime(dto.getTransitTime());
        if (dto.getFrequency() != null) pricing.setFrequency(dto.getFrequency());
        if (dto.getStatus() != null) pricing.setStatus(dto.getStatus());

        return pricingRepository.save(pricing);
    }

    @Transactional
    public void delete(Long id) {
        Pricing pricing = findById(id);
        pricingRepository.delete(pricing);
    }

    @Transactional
    public void deactivate(Long id) {
        Pricing pricing = findById(id);
        pricing.setStatus("inactive");
        pricingRepository.save(pricing);
    }
}
