package com.example.garage.controller;
import com.example.garage.dto.garageDTO.GarageCreateRequest;
import com.example.garage.dto.garageDTO.GarageResponse;
import com.example.garage.dto.garageDTO.GarageUpdateRequest;
import com.example.garage.service.GarageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/garages")
public class GarageController {

    private final GarageService garageService;

    public GarageController(GarageService garageService) {
        this.garageService = garageService;
    }

    @PostMapping
    public GarageResponse addGarage(@Valid @RequestBody GarageCreateRequest request) {
        return garageService.addGarage(request);
    }

    @PutMapping("/{id}")
    public GarageResponse update(@PathVariable Long id, @Valid @RequestBody GarageUpdateRequest request) {
        return garageService.updateGarage(id, request);
    }

    @GetMapping("/{id}")
    public GarageResponse get(@PathVariable Long id) {
        return garageService.getGarageById(id);
    }

    @GetMapping
    public Page<GarageResponse> list(Pageable pageable) {
        return garageService.garageList(pageable);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        garageService.delete(id);
    }
}
