package com.trackease.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateShipmentRequest(
    @NotBlank String senderName,
    @NotBlank String receiverName,
    @NotBlank String destination
) {}
