package com.example.garage.dto.AccessoryDTO;

public record AccessoryResponse(
        Long id,
        Long vehicleId,
        String name,
        String description,
        Double price,
        String type
) {}
