
package com.trackease.repository;

import com.trackease.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    boolean existsByTrackingNumber(String trackingNumber);

    // NEW: Find shipments assigned to a delivery person
    List<Shipment> findByDeliveryPersonIdOrderByCreatedAtDesc(
            String deliveryPersonId
    );
}
