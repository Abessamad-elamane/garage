package com.example.garage.controller;

import com.example.garage.dto.AccessoryDTO.AccessoryCreateRequest;
import com.example.garage.dto.AccessoryDTO.AccessoryResponse;
import com.example.garage.dto.AccessoryDTO.AccessoryUpdateRequest;
import com.example.garage.service.AccessoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accessories")
public class AccessoryController {

    private final AccessoryService accessoryService;

    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    @PostMapping("/vehicles/{vehicleId}")
    public AccessoryResponse addAccessory(
            @PathVariable Long vehicleId,
            @Valid @RequestBody AccessoryCreateRequest request
    ) {
        return accessoryService.addAccessory(vehicleId, request);
    }

    @GetMapping("/vehicles/{vehicleId}")
    public Page<AccessoryResponse> listByVehicle(
            @PathVariable Long vehicleId,
            Pageable pageable
    ) {
        return accessoryService.listByVehicle(vehicleId, pageable);
    }

    @PutMapping("/{id}")
    public AccessoryResponse update(@PathVariable Long id, @Valid @RequestBody AccessoryUpdateRequest request) {
        return accessoryService.updateAccessory(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        accessoryService.delete(id);
    }
}
