package com.example.garage.controller;

import com.example.garage.dto.vehiculeDTO.VehicleCreateRequest;
import com.example.garage.dto.vehiculeDTO.VehicleResponse;
import com.example.garage.dto.vehiculeDTO.VehicleUpdateRequest;
import com.example.garage.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping("/{garageId}")
    public VehicleResponse addVehicule(
            @PathVariable Long garageId,
            @Valid @RequestBody VehicleCreateRequest request
    ) {
        return vehicleService.addVehicule(garageId, request);
    }

    @GetMapping("/list/{garageId}")
    public Page<VehicleResponse> listByGarage(
            @PathVariable Long garageId,
            Pageable pageable
    ) {
        return vehicleService.listByGarage(garageId, pageable);
    }

    @PutMapping("/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleUpdateRequest request) {
        return vehicleService.updateVehicule(id, request);
    }

    @GetMapping("/{brand}")
    public Page<VehicleResponse> listByBrand(
            @PathVariable String brand,
            Pageable pageable
    ) {
        return vehicleService.listByBrand(brand, pageable);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }
}
