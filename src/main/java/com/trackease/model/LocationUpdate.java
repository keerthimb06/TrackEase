package com.trackease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "location_updates")
public class LocationUpdate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "shipment_id")
    private Shipment shipment;
    @Column(nullable = false) private Double latitude;
    @Column(nullable = false) private Double longitude;
    @Column(nullable = false) private LocalDateTime recordedAt = LocalDateTime.now();

    protected LocationUpdate() {}
    public LocationUpdate(Shipment shipment, Double latitude, Double longitude) {
        this.shipment = shipment; this.latitude = latitude; this.longitude = longitude;
    }
    public Long getId() { return id; }
    public Shipment getShipment() { return shipment; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
