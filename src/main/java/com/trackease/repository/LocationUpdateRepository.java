package com.trackease.repository;

import com.trackease.model.LocationUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LocationUpdateRepository extends JpaRepository<LocationUpdate, Long> {
    List<LocationUpdate> findTop50ByShipment_TrackingNumberOrderByRecordedAtDesc(String trackingNumber);
}
