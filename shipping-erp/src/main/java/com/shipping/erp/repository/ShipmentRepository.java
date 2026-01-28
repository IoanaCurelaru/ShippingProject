package com.shipping.erp.repository;

import com.shipping.erp.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByShipmentNumber(String shipmentNumber);

    Optional<Shipment> findByBlNumber(String blNumber);

    List<Shipment> findByCurrentStatus(String status);

    List<Shipment> findByCustomerCustomerId(Long customerId);

    @Query("SELECT s FROM Shipment s WHERE s.currentStatus IN :statuses")
    List<Shipment> findByStatuses(@Param("statuses") List<String> statuses);

    @Query("SELECT s FROM Shipment s WHERE s.currentStatus NOT IN ('delivered', 'cancelled')")
    List<Shipment> findActiveShipments();

    @Query("SELECT s FROM Shipment s WHERE s.currentStatus = 'in_transit'")
    List<Shipment> findInTransitShipments();

    @Query("SELECT s FROM Shipment s WHERE s.departureDate BETWEEN :startDate AND :endDate")
    List<Shipment> findByDepartureDateBetween(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Query("SELECT s FROM Shipment s WHERE s.originPort = :origin AND s.destinationPort = :destination")
    List<Shipment> findByRoute(@Param("origin") String origin, @Param("destination") String destination);

    @Query("SELECT DISTINCT s.originPort FROM Shipment s WHERE s.originPort IS NOT NULL")
    List<String> findDistinctOriginPorts();

}
