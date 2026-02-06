package com.example.garage.service;

import com.example.garage.dto.vehiculeDTO.VehicleCreateRequest;
import com.example.garage.messaging.VehicleEventPublisher;
import com.example.garage.utils.ExceptionMessage;
import com.example.garage.entity.GarageEntity;
import com.example.garage.entity.VehicleEntity;
import com.example.garage.repository.GarageRepository;
import com.example.garage.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleServiceTest {

    @Test
    void addVehicule_shouldThrow_whenGarageHas50Vehicles() {
        VehicleRepository vehicleRepo = mock(VehicleRepository.class);
        GarageRepository garageRepo = mock(GarageRepository.class);
        VehicleEventPublisher vehicleEventPublisher = mock(VehicleEventPublisher.class);

        VehicleService service = new VehicleService(vehicleRepo, garageRepo, vehicleEventPublisher);

        Long garageId = 1L;
        GarageEntity garage = new GarageEntity();
        garage.setId(garageId);

        when(garageRepo.findById(garageId)).thenReturn(Optional.of(garage));
        when(vehicleRepo.countByGarageId(garageId)).thenReturn(50L);

        ExceptionMessage ex = assertThrows(ExceptionMessage.class,
                () -> service.addVehicule(garageId, new VehicleCreateRequest("Renault", 2020, "Diesel"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(vehicleRepo, never()).save(any());
    }

    @Test
    void addVehicule_shouldSave_whenGarageHasLessThan50Vehicles() {
        VehicleRepository vehicleRepo = mock(VehicleRepository.class);
        GarageRepository garageRepo = mock(GarageRepository.class);
        VehicleEventPublisher vehicleEventPublisher = mock(VehicleEventPublisher.class);
        VehicleService service = new VehicleService(vehicleRepo, garageRepo, vehicleEventPublisher);

        Long garageId = 1L;
        GarageEntity garage = new GarageEntity();
        garage.setId(garageId);

        when(garageRepo.findById(garageId)).thenReturn(Optional.of(garage));
        when(vehicleRepo.countByGarageId(garageId)).thenReturn(49L);

        VehicleEntity saved = new VehicleEntity();
        saved.setId(10L);
        saved.setGarage(garage);
        saved.setBrand("Renault");
        saved.setFabricationYear(2020);
        saved.setFuelType("Diesel");

        when(vehicleRepo.save(any(VehicleEntity.class))).thenReturn(saved);

        var resp = service.addVehicule(garageId, new VehicleCreateRequest("Renault", 2020, "Diesel"));

        assertEquals(10L, resp.id());
        assertEquals(garageId, resp.garageId());
        assertEquals("Renault", resp.brand());

        ArgumentCaptor<VehicleEntity> captor = ArgumentCaptor.forClass(VehicleEntity.class);
        verify(vehicleRepo).save(captor.capture());
        assertEquals("Renault", captor.getValue().getBrand());
        assertEquals(2020, captor.getValue().getFabricationYear());
        assertEquals("Diesel", captor.getValue().getFuelType());
        assertEquals(garage, captor.getValue().getGarage());
    }
}

