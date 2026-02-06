package com.example.garage.messaging;

import java.time.Instant;

public record VehicleCreatedEvent(
        Long vehicleId,
        Long garageId,
        String brand,
        Integer fabricationYear,
        String fuelType,
        Instant createdAt
) {}
