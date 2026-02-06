package com.example.garage.dto.AccessoryDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AccessoryUpdateRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull Double price,
        @NotBlank String type
) {
}
