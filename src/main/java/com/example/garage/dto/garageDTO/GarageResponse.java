package com.example.garage.dto.garageDTO;

import com.example.garage.entity.GarageEntity;
import java.time.DayOfWeek;

import java.util.List;
import java.util.Map;

public record GarageResponse(

        Long id,
        String name,
        String address,
        String telephone,
        String email,

        Map<DayOfWeek, List<GarageEntity.OpeningTime>> horairesOuverture

) {}
