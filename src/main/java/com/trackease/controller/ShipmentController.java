
package com.trackease.controller;

import com.trackease.dto.CreateShipmentRequest;
import com.trackease.dto.LocationRequest;
import com.trackease.model.LocationUpdate;
import com.trackease.model.Role;
import com.trackease.model.Shipment;
import com.trackease.model.User;
import com.trackease.repository.LocationUpdateRepository;
import com.trackease.repository.ShipmentRepository;
import com.trackease.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentRepository shipments;
    private final LocationUpdateRepository locations;
    private final UserRepository userRepository;

    public ShipmentController(
            ShipmentRepository shipments,
            LocationUpdateRepository locations,
            UserRepository userRepository) {

        this.shipments = shipments;
        this.locations = locations;
        this.userRepository = userRepository;
    }

    // Get all shipments - ADMIN only
    @GetMapping
    public List<Shipment> getAllShipments() {
        return shipments.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }

    // Get shipments assigned to the logged-in delivery person
    @GetMapping("/assigned")
    public List<Shipment> getAssignedShipments(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        if (user.getRole() != Role.DELIVERY_PERSON
                || user.getDeliveryPersonId() == null
                || user.getDeliveryPersonId().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Delivery person access required"
            );
        }

        return shipments.findByDeliveryPersonIdOrderByCreatedAtDesc(
                user.getDeliveryPersonId()
        );
    }

    // Create shipment - ADMIN only
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Shipment create(
            @Valid @RequestBody CreateShipmentRequest request) {

        String tracking = "TE" +
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 10)
                        .toUpperCase(Locale.ROOT);

        Shipment shipment = new Shipment();

        shipment.setTrackingNumber(tracking);
        shipment.setSenderName(request.senderName());
        shipment.setReceiverName(request.receiverName());
        shipment.setDestination(request.destination());

        return shipments.save(shipment);
    }

    // Public shipment tracking
    @GetMapping("/{trackingNumber}")
    public Shipment track(
            @PathVariable String trackingNumber) {

        return findShipment(trackingNumber);
    }

    // Update GPS location - assigned delivery person only
    @PostMapping("/{trackingNumber}/location")
    public Map<String, Object> updateLocation(
            @PathVariable String trackingNumber,
            @Valid @RequestBody LocationRequest request,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        Shipment shipment = findShipment(trackingNumber);

        verifyDeliveryOwnership(user, shipment);

        shipment.setLatitude(request.latitude());
        shipment.setLongitude(request.longitude());
        shipment.setLastLocationAt(LocalDateTime.now());

        shipments.save(shipment);

        LocationUpdate saved = locations.save(
                new LocationUpdate(
                        shipment,
                        request.latitude(),
                        request.longitude()
                )
        );

        return Map.of(
                "message", "Location received",
                "recordedAt", saved.getRecordedAt()
        );
    }

    // Public location history
    @GetMapping("/{trackingNumber}/locations")
    public List<LocationUpdate> locationHistory(
            @PathVariable String trackingNumber) {

        findShipment(trackingNumber);

        return locations
                .findTop50ByShipment_TrackingNumberOrderByRecordedAtDesc(
                        trackingNumber
                );
    }

    // Update shipment status - ADMIN or assigned delivery person
    @PatchMapping("/{trackingNumber}/status")
    public Shipment updateStatus(
            @PathVariable String trackingNumber,
            @RequestParam String status,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        Shipment shipment = findShipment(trackingNumber);

        if (user.getRole() == Role.DELIVERY_PERSON) {
            verifyDeliveryOwnership(user, shipment);
        } else if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update shipment status"
            );
        }

        Set<String> allowed = Set.of(
                "BOOKED",
                "PICKED_UP",
                "IN_TRANSIT",
                "OUT_FOR_DELIVERY",
                "DELIVERED"
        );

        String normalized = status.toUpperCase(Locale.ROOT);

        if (!allowed.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported status"
            );
        }

        shipment.setStatus(normalized);

        return shipments.save(shipment);
    }

    // Find currently authenticated user
    private User getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User account not found"
                ));
    }

    // Verify that a delivery person owns the shipment assignment
    private void verifyDeliveryOwnership(
            User user,
            Shipment shipment) {

        if (user.getRole() != Role.DELIVERY_PERSON
                || user.getDeliveryPersonId() == null
                || !user.getDeliveryPersonId().equals(
                shipment.getDeliveryPersonId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This shipment is not assigned to you"
            );
        }
    }

    // Find shipment using tracking number
    private Shipment findShipment(String trackingNumber) {

        return shipments.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tracking number not found"
                ));
    }
}
