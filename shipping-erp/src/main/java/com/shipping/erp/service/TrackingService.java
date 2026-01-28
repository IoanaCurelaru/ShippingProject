package com.shipping.erp.service;

import com.shipping.erp.dto.TrackingDTO;
import com.shipping.erp.entity.Shipment;
import com.shipping.erp.entity.Tracking;
import com.shipping.erp.exception.ResourceNotFoundException;
import com.shipping.erp.repository.ShipmentRepository;
import com.shipping.erp.repository.TrackingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrackingService {

    private final TrackingRepository trackingRepository;
    private final ShipmentRepository shipmentRepository;

    public List<Tracking> findAll() {
        return trackingRepository.findAll();
    }

    public Tracking findById(Long id) {
        return trackingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking event not found with id: " + id));
    }

    public List<Tracking> findByShipmentId(Long shipmentId) {
        return trackingRepository.findByShipmentIdOrderByEventDateDesc(shipmentId);
    }

    public Tracking getLatestEvent(Long shipmentId) {
        return trackingRepository.findFirstByShipmentShipmentIdOrderByEventDateDesc(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("No tracking events found for shipment: " + shipmentId));
    }

    public List<Tracking> findByEventType(String eventType) {
        return trackingRepository.findByEventType(eventType);
    }

    public List<Tracking> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return trackingRepository.findRecentEvents(start).stream()
                .filter(t -> t.getEventDate() != null && !t.getEventDate().isAfter(end))
                .toList();
    }

    public List<Tracking> findByLocation(String location) {
        // Use the available query with string matching
        return trackingRepository.findAll().stream()
                .filter(t -> t.getLocation() != null
                        && t.getLocation().toLowerCase().contains(location.toLowerCase()))
                .toList();
    }

    @Transactional
    public Tracking create(TrackingDTO dto) {
        Shipment shipment = shipmentRepository.findById(dto.getShipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        Tracking tracking = Tracking.builder()
                .shipment(shipment)
                .eventDate(dto.getEventDate() != null ? dto.getEventDate() : LocalDateTime.now())
                .eventType(dto.getEventType())
                .location(dto.getLocation())
                .description(dto.getDescription())
                .build();

        return trackingRepository.save(tracking);
    }

    @Transactional
    public Tracking update(Long id, TrackingDTO dto) {
        Tracking tracking = findById(id);

        if (dto.getEventDate() != null) {
            tracking.setEventDate(dto.getEventDate());
        }
        if (dto.getEventType() != null) {
            tracking.setEventType(dto.getEventType());
        }
        if (dto.getLocation() != null) {
            tracking.setLocation(dto.getLocation());
        }
        if (dto.getDescription() != null) {
            tracking.setDescription(dto.getDescription());
        }

        return trackingRepository.save(tracking);
    }

    @Transactional
    public void delete(Long id) {
        Tracking tracking = findById(id);
        trackingRepository.delete(tracking);
    }

    public long countEventsByShipment(Long shipmentId) {
        return trackingRepository.findByShipmentShipmentIdOrderByEventDateAsc(shipmentId).size();
    }
}
