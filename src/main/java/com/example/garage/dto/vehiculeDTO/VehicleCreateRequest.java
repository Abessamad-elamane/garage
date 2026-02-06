package com.example.garage.dto.vehiculeDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleCreateRequest(
        @NotBlank String brand,
        @NotNull Integer fabricationYear,
        @NotBlank String fuelType
) {}
