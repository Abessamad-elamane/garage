package com.example.garage.service;

import com.example.garage.dto.AccessoryDTO.AccessoryCreateRequest;
import com.example.garage.dto.AccessoryDTO.AccessoryResponse;
import com.example.garage.dto.AccessoryDTO.AccessoryUpdateRequest;
import com.example.garage.utils.ExceptionMessage;
import com.example.garage.entity.AccessoryEntity;
import com.example.garage.entity.VehicleEntity;
import com.example.garage.repository.AccessoryRepository;
import com.example.garage.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AccessoryService {

    private final AccessoryRepository accessoryRepository;
    private final VehicleRepository vehicleRepository;

    public AccessoryService(AccessoryRepository accessoryRepository, VehicleRepository vehicleRepository) {
        this.accessoryRepository = accessoryRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public AccessoryResponse addAccessory(Long vehicleId, AccessoryCreateRequest request) {
        VehicleEntity vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ExceptionMessage("Vehicle not found: " + vehicleId, HttpStatus.NOT_FOUND));

        AccessoryEntity accessory = new AccessoryEntity();
        accessory.setVehicle(vehicle);
        accessory.setName(request.name());
        accessory.setDescription(request.description());
        accessory.setPrice(request.price());
        accessory.setType(request.type());

        AccessoryEntity saved = accessoryRepository.save(accessory);
        return mapToResponse(saved);
    }

    public AccessoryResponse updateAccessory(Long accessoryId, AccessoryUpdateRequest request) {
        AccessoryEntity accessory = accessoryRepository.findById(accessoryId)
                .orElseThrow(() -> new ExceptionMessage("Accessory not found: " + accessoryId, HttpStatus.NOT_FOUND));

        accessory.setName(request.name());
        accessory.setDescription(request.description());
        accessory.setPrice(request.price());
        accessory.setType(request.type());

        return mapToResponse(accessoryRepository.save(accessory));
    }

    // list accessories of a vehicle (pagination + sort)
    public Page<AccessoryResponse> listByVehicle(Long vehicleId, Pageable pageable) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ExceptionMessage("Vehicle not found: " + vehicleId, HttpStatus.NOT_FOUND);
        }

        return accessoryRepository.findByVehicleId(vehicleId, pageable)
                .map(this::mapToResponse);
    }

    private AccessoryResponse mapToResponse(AccessoryEntity a) {
        return new AccessoryResponse(
                a.getId(),
                a.getVehicle().getId(),
                a.getName(),
                a.getDescription(),
                a.getPrice(),
                a.getType()
        );
    }

    public void delete(Long accessoryId) {
        if (!accessoryRepository.existsById(accessoryId)) {
            throw new ExceptionMessage("Accessory not found: " + accessoryId, HttpStatus.NOT_FOUND);
        }
        accessoryRepository.deleteById(accessoryId);
    }
}
