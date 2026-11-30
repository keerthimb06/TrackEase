
package com.trackease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String trackingNumber;

    @Column(nullable = false)
    private String senderName;

    @Column(nullable = false)
    private String receiverName;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false)
    private String status = "BOOKED";

    private Double latitude;

    private Double longitude;

    private LocalDateTime lastLocationAt;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // NEW: Delivery personnel assignment
    @Column(name = "delivery_person_id")
    private String deliveryPersonId;

    public Long getId() {
        return id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String v) {
        this.trackingNumber = v;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String v) {
        this.senderName = v;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String v) {
        this.receiverName = v;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String v) {
        this.destination = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double v) {
        this.latitude = v;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double v) {
        this.longitude = v;
    }

    public LocalDateTime getLastLocationAt() {
        return lastLocationAt;
    }

    public void setLastLocationAt(LocalDateTime v) {
        this.lastLocationAt = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // NEW: Delivery personnel getter and setter
    public String getDeliveryPersonId() {
        return deliveryPersonId;
    }

    public void setDeliveryPersonId(String deliveryPersonId) {
        this.deliveryPersonId = deliveryPersonId;
    }
}
