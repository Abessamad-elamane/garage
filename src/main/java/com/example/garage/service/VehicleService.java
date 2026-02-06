package com.example.garage.service;

import com.example.garage.dto.vehiculeDTO.VehicleCreateRequest;
import com.example.garage.dto.vehiculeDTO.VehicleResponse;
import com.example.garage.dto.vehiculeDTO.VehicleUpdateRequest;
import com.example.garage.messaging.VehicleCreatedEvent;
import com.example.garage.messaging.VehicleEventPublisher;
import com.example.garage.utils.ExceptionMessage;
import com.example.garage.entity.GarageEntity;
import com.example.garage.entity.VehicleEntity;
import com.example.garage.repository.GarageRepository;
import com.example.garage.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final GarageRepository garageRepository;
    private final VehicleEventPublisher vehicleEventPublisher;
    private static final int MAX_VEHICLES_PER_GARAGE = 50;

    public VehicleService(
            VehicleRepository vehicleRepository,
            GarageRepository garageRepository,
            VehicleEventPublisher vehicleEventPublisher
    ) {
        this.vehicleRepository = vehicleRepository;
        this.garageRepository = garageRepository;
        this.vehicleEventPublisher = vehicleEventPublisher;
    }
    
    public VehicleResponse addVehicule(Long garageId, VehicleCreateRequest request) {

        // check if exist
        GarageEntity garage = garageRepository.findById(garageId)
                .orElseThrow(() -> new ExceptionMessage(
                        "Garage not found: " + garageId,
                        HttpStatus.NOT_FOUND
                        ));

        // nbr of cars in garage
        long vehiclesCount = vehicleRepository.countByGarageId(garageId);

        // check nbr cars inside the garage
        if (vehiclesCount >= MAX_VEHICLES_PER_GARAGE) {
            throw new ExceptionMessage(
                    "Garage " + garageId + " already has " + vehiclesCount +
                            " vehicles. Maximum allowed is 50.",
                    HttpStatus.NOT_ACCEPTABLE
            );
        }
        
        VehicleEntity vehicle = new VehicleEntity();
        vehicle.setBrand(request.brand());
        vehicle.setFabricationYear(request.fabricationYear());
        vehicle.setFuelType(request.fuelType());
        vehicle.setGarage(garage);

        VehicleEntity saved = vehicleRepository.save(vehicle);

        vehicleEventPublisher.publishVehicleCreated(
                new VehicleCreatedEvent(
                        saved.getId(),
                        saved.getGarage().getId(),
                        saved.getBrand(),
                        saved.getFabricationYear(),
                        saved.getFuelType(),
                        Instant.now()
                )
        );

        return mapToResponse(saved);
    }

    public VehicleResponse updateVehicule(Long vehicleId, VehicleUpdateRequest request) {
        VehicleEntity vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ExceptionMessage("Vehicle not found: " + vehicleId, HttpStatus.NOT_FOUND));

        vehicle.setBrand(request.brand());
        vehicle.setFabricationYear(request.fabricationYear());
        vehicle.setFuelType(request.fuelType());

        return mapToResponse(vehicleRepository.save(vehicle));
    }
    
    public Page<VehicleResponse> listByGarage(Long garageId, Pageable pageable) {

        if (!garageRepository.existsById(garageId)) {
            throw new ExceptionMessage(
                    "Garage not found: " + garageId,
                            HttpStatus.NOT_FOUND
                    );
        }

        return vehicleRepository.findByGarageId(garageId, pageable)
                .map(this::mapToResponse);
    }

    private VehicleResponse mapToResponse(VehicleEntity v) {
        return new VehicleResponse(
                v.getId(),
                v.getGarage().getId(),
                v.getBrand(),
                v.getFabricationYear(),
                v.getFuelType()
        );
    }

    public Page<VehicleResponse> listByBrand(String brand, Pageable pageable) {
        return vehicleRepository.findByBrandIgnoreCase(brand, pageable)
                .map(this::mapToResponse);
    }

    public void delete(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ExceptionMessage("Vehicle not found: " + vehicleId, HttpStatus.NOT_FOUND);
        }
        vehicleRepository.deleteById(vehicleId);
    }

}
