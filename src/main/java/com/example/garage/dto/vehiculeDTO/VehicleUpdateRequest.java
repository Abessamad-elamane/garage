package com.example.garage.dto.vehiculeDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleUpdateRequest(
        @NotBlank String brand,
        @NotNull Integer fabricationYear,
        @NotBlank String fuelType
) {
}
