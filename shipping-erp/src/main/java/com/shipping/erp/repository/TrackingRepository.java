package com.shipping.erp.repository;

import com.shipping.erp.entity.Tracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingRepository extends JpaRepository<Tracking, Long> {

    List<Tracking> findByShipmentShipmentIdOrderByEventDateAsc(Long shipmentId);

    List<Tracking> findByEventType(String eventType);

    @Query("SELECT t FROM Tracking t WHERE t.shipment.shipmentId = :shipmentId ORDER BY t.eventDate DESC")
    List<Tracking> findByShipmentIdOrderByEventDateDesc(@Param("shipmentId") Long shipmentId);

    Optional<Tracking> findFirstByShipmentShipmentIdOrderByEventDateDesc(Long shipmentId);

    @Query("SELECT t FROM Tracking t WHERE t.eventDate >= :since ORDER BY t.eventDate DESC")
    List<Tracking> findRecentEvents(@Param("since") LocalDateTime since);

    @Query("SELECT DISTINCT t.location FROM Tracking t WHERE t.location IS NOT NULL")
    List<String> findDistinctLocations();

}
