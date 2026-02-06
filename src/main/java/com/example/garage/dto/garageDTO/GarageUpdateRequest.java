package com.example.garage.dto.garageDTO;

import com.example.garage.entity.GarageEntity;
import java.time.DayOfWeek;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record GarageUpdateRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank String telephone,
        @NotBlank @Email String email,

        @NotNull
        Map<DayOfWeek, List<GarageEntity.@Valid OpeningTime>> horairesOuverture
) {
}
