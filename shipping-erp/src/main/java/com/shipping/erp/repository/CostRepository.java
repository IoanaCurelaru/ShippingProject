package com.shipping.erp.repository;

import com.shipping.erp.entity.Cost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CostRepository extends JpaRepository<Cost, Long> {

    List<Cost> findByShipmentShipmentId(Long shipmentId);

    List<Cost> findByCostCategory(String costCategory);

    List<Cost> findByCostType(String costType);

    List<Cost> findByPaymentStatus(String paymentStatus);

    @Query("SELECT SUM(c.amount * c.exchangeRate) FROM Cost c WHERE c.shipment.shipmentId = :shipmentId")
    BigDecimal getTotalCostsForShipment(@Param("shipmentId") Long shipmentId);

    @Query("SELECT c.costType, SUM(c.amount * c.exchangeRate) FROM Cost c GROUP BY c.costType ORDER BY SUM(c.amount * c.exchangeRate) DESC")
    List<Object[]> getCostsByType();


}
