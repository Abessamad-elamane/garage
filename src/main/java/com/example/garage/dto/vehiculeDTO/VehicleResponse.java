package com.example.garage.dto.vehiculeDTO;

public record VehicleResponse(
        Long id,
        Long garageId,
        String brand,
        Integer fabricationYear,
        String fuelType
) {}
