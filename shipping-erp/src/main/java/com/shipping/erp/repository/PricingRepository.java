package com.shipping.erp.repository;

import com.shipping.erp.entity.Pricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PricingRepository extends JpaRepository<Pricing, Long> {

    List<Pricing> findByStatus(String status);

    List<Pricing> findByContainerType(String containerType);

    List<Pricing> findByCarrier(String carrier);

    @Query("SELECT p FROM Pricing p WHERE p.status = 'active' AND CURRENT_DATE BETWEEN p.validFrom AND p.validTo")
    List<Pricing> findActivePricing();

    @Query("""
            SELECT p FROM Pricing p
            WHERE p.originPort = :origin
            AND p.destinationPort = :destination
            AND p.status = 'active'
            AND CURRENT_DATE BETWEEN p.validFrom AND p.validTo
            """)
    List<Pricing> findByRoute(@Param("origin") String origin, @Param("destination") String destination);

    @Query("""
            SELECT p FROM Pricing p
            WHERE p.originPort = :origin
            AND p.destinationPort = :destination
            AND p.containerType = :containerType
            AND p.status = 'active'
            AND CURRENT_DATE BETWEEN p.validFrom AND p.validTo
            """)
    Optional<Pricing> findByRouteAndContainerType(@Param("origin") String origin,
                                                   @Param("destination") String destination,
                                                   @Param("containerType") String containerType);

    @Query("SELECT DISTINCT p.originPort FROM Pricing p WHERE p.status = 'active'")
    List<String> findDistinctOriginPorts();

    @Query("SELECT DISTINCT p.destinationPort FROM Pricing p WHERE p.status = 'active'")
    List<String> findDistinctDestinationPorts();

    @Query("SELECT DISTINCT p.carrier FROM Pricing p WHERE p.carrier IS NOT NULL AND p.status = 'active'")
    List<String> findDistinctCarriers();

    @Query("SELECT p FROM Pricing p WHERE p.validTo BETWEEN CURRENT_DATE AND :expiryDate")
    List<Pricing> findExpiringPricing(@Param("expiryDate") LocalDate expiryDate);

    @Query("SELECT p FROM Pricing p WHERE p.validTo < CURRENT_DATE AND p.status = 'active'")
    List<Pricing> findExpiredActivePricing();
}
