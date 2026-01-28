package com.shipping.erp.service;

import com.shipping.erp.dto.ShipmentDTO;
import com.shipping.erp.entity.Customer;
import com.shipping.erp.entity.Pricing;
import com.shipping.erp.entity.Shipment;
import com.shipping.erp.entity.Tracking;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final PricingRepository pricingRepository;
    private final TrackingRepository trackingRepository;
    private final CostRepository costRepository;
    private final InvoiceRepository invoiceRepository;

    public List<Shipment> findAll() {
        return shipmentRepository.findAll();
    }

    public Shipment findById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id));
    }

    public Shipment findByShipmentNumber(String shipmentNumber) {
        return shipmentRepository.findByShipmentNumber(shipmentNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with number: " + shipmentNumber));
    }

    public List<Shipment> findByStatus(String status) {
        return shipmentRepository.findByCurrentStatus(status);
    }

    public List<Shipment> findActiveShipments() {
        return shipmentRepository.findActiveShipments();
    }

    public List<Shipment> findInTransitShipments() {
        return shipmentRepository.findInTransitShipments();
    }

    public List<Shipment> findByCustomerId(Long customerId) {
        return shipmentRepository.findByCustomerCustomerId(customerId);
    }

    public List<Shipment> findByRoute(String origin, String destination) {
        return shipmentRepository.findByRoute(origin, destination);
    }

    public List<Shipment> findByDepartureDateRange(LocalDate start, LocalDate end) {
        return shipmentRepository.findByDepartureDateBetween(start, end);
    }

    @Transactional
    public Shipment create(ShipmentDTO dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Pricing pricing = null;
        if (dto.getPricingId() != null) {
            pricing = pricingRepository.findById(dto.getPricingId()).orElse(null);
        }

        String shipmentNumber = generateShipmentNumber();

        Shipment shipment = Shipment.builder()
                .shipmentNumber(shipmentNumber)
                .blNumber(dto.getBlNumber())
                .customer(customer)
                .pricing(pricing)
                .originPort(dto.getOriginPort())
                .destinationPort(dto.getDestinationPort())
                .vesselName(dto.getVesselName())
                .voyageNumber(dto.getVoyageNumber())
                .bookingDate(dto.getBookingDate() != null ? dto.getBookingDate() : LocalDate.now())
                .departureDate(dto.getDepartureDate())
                .arrivalDate(dto.getArrivalDate())
                .estimatedDeliveryDate(dto.getEstimatedDeliveryDate())
                .currentStatus("booked")
                .cargoDescription(dto.getCargoDescription())
                .containerType(dto.getContainerType() != null ? dto.getContainerType() : "20ft")
                .containerQuantity(dto.getContainerQuantity() != null ? dto.getContainerQuantity() : 1)
                .totalWeight(dto.getTotalWeight())
                .agreedFreightRate(dto.getAgreedFreightRate())
                .agreedCurrency(dto.getAgreedCurrency() != null ? dto.getAgreedCurrency() : "EUR")
                .notes(dto.getNotes())
                .build();

        shipment = shipmentRepository.save(shipment);

        // Add initial tracking event
        addTrackingEvent(shipment.getShipmentId(), "booked", dto.getOriginPort(), "Booking confirmed");

        return shipment;
    }

    @Transactional
    public Shipment update(Long id, ShipmentDTO dto) {
        Shipment shipment = findById(id);

        if (dto.getBlNumber() != null) shipment.setBlNumber(dto.getBlNumber());
        if (dto.getOriginPort() != null) shipment.setOriginPort(dto.getOriginPort());
        if (dto.getDestinationPort() != null) shipment.setDestinationPort(dto.getDestinationPort());
        if (dto.getVesselName() != null) shipment.setVesselName(dto.getVesselName());
        if (dto.getVoyageNumber() != null) shipment.setVoyageNumber(dto.getVoyageNumber());
        if (dto.getDepartureDate() != null) shipment.setDepartureDate(dto.getDepartureDate());
        if (dto.getArrivalDate() != null) shipment.setArrivalDate(dto.getArrivalDate());
        if (dto.getEstimatedDeliveryDate() != null) shipment.setEstimatedDeliveryDate(dto.getEstimatedDeliveryDate());
        if (dto.getCargoDescription() != null) shipment.setCargoDescription(dto.getCargoDescription());
        if (dto.getContainerType() != null) shipment.setContainerType(dto.getContainerType());
        if (dto.getContainerQuantity() != null) shipment.setContainerQuantity(dto.getContainerQuantity());
        if (dto.getTotalWeight() != null) shipment.setTotalWeight(dto.getTotalWeight());
        if (dto.getAgreedFreightRate() != null) shipment.setAgreedFreightRate(dto.getAgreedFreightRate());
        if (dto.getNotes() != null) shipment.setNotes(dto.getNotes());

        return shipmentRepository.save(shipment);
    }

    @Transactional
    public Shipment updateStatus(Long id, String newStatus, String location, String description) {
        Shipment shipment = findById(id);
        String oldStatus = shipment.getCurrentStatus();

        shipment.setCurrentStatus(newStatus);

        // Update dates based on status
        if ("in_transit".equals(newStatus) && shipment.getDepartureDate() == null) {
            shipment.setDepartureDate(LocalDate.now());
        }
        if (("arrived".equals(newStatus) || "delivered".equals(newStatus)) && shipment.getArrivalDate() == null) {
            shipment.setArrivalDate(LocalDate.now());
        }

        shipment = shipmentRepository.save(shipment);

        // Add tracking event
        String eventType = mapStatusToEventType(newStatus);
        String desc = description != null ? description : "Status changed from " + oldStatus + " to " + newStatus;
        addTrackingEvent(id, eventType, location, desc);

        return shipment;
    }

    @Transactional
    public void addTrackingEvent(Long shipmentId, String eventType, String location, String description) {
        Shipment shipment = findById(shipmentId);

        Tracking tracking = Tracking.builder()
                .shipment(shipment)
                .eventDate(LocalDateTime.now())
                .eventType(eventType)
                .location(location)
                .description(description)
                .build();

        trackingRepository.save(tracking);
    }

    @Transactional
    public void delete(Long id) {
        Shipment shipment = findById(id);
        shipmentRepository.delete(shipment);
    }

    public BigDecimal calculateProfit(Long shipmentId) {
        Shipment shipment = findById(shipmentId);

        // Get revenue from invoice
        BigDecimal revenue = invoiceRepository.findByShipmentShipmentId(shipmentId)
                .map(i -> i.getTotalAmount() != null ? i.getTotalAmount() : BigDecimal.ZERO)
                .orElse(shipment.getAgreedFreightRate() != null ? shipment.getAgreedFreightRate() : BigDecimal.ZERO);

        // Get total costs
        BigDecimal costs = costRepository.getTotalCostsForShipment(shipmentId);
        if (costs == null) costs = BigDecimal.ZERO;

        return revenue.subtract(costs);
    }

    public BigDecimal calculateProfitMargin(Long shipmentId) {
        Shipment shipment = findById(shipmentId);

        BigDecimal revenue = invoiceRepository.findByShipmentShipmentId(shipmentId)
                .map(i -> i.getTotalAmount() != null ? i.getTotalAmount() : BigDecimal.ZERO)
                .orElse(shipment.getAgreedFreightRate() != null ? shipment.getAgreedFreightRate() : BigDecimal.ZERO);

        if (revenue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal profit = calculateProfit(shipmentId);
        return profit.divide(revenue, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    private String generateShipmentNumber() {
        String prefix = "SHP-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy")) + "-";
        long count = shipmentRepository.count() + 1;
        return prefix + String.format("%05d", count);
    }

    private String mapStatusToEventType(String status) {
        return switch (status) {
            case "booked" -> "booked";
            case "loaded" -> "loaded";
            case "in_transit" -> "departed";
            case "arrived" -> "arrived";
            case "delivered" -> "delivered";
            default -> "in_transit";
        };
    }
}
