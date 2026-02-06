package com.example.garage.service;

import com.example.garage.dto.garageDTO.GarageCreateRequest;
import com.example.garage.dto.garageDTO.GarageResponse;
import com.example.garage.dto.garageDTO.GarageUpdateRequest;
import java.time.DayOfWeek;
import com.example.garage.utils.ExceptionMessage;
import com.example.garage.entity.GarageEntity;
import com.example.garage.repository.GarageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GarageService {

    private final GarageRepository garageRepository;

    public GarageService(GarageRepository garageRepository) {
        this.garageRepository = garageRepository;
    }

    public GarageResponse addGarage(GarageCreateRequest request) {
        GarageEntity garage = new GarageEntity();
        garage.setName(request.name());
        garage.setAddress(request.address());
        garage.setTelephone(request.telephone());
        garage.setEmail(request.email());
        garage.setHorairesOuverture(request.horairesOuverture());

        GarageEntity saved = garageRepository.save(garage);
        return mapToResponseDto(saved);
    }
    public GarageResponse updateGarage(Long id, GarageUpdateRequest request) {
        GarageEntity garage = garageRepository.findById(id)
                .orElseThrow(() -> new ExceptionMessage("Garage not found: " + id, HttpStatus.NOT_FOUND));

        mapDtoToEntity(request, garage);

        GarageEntity saved = garageRepository.save(garage);
        return mapToResponseDto(saved);
    }
    public GarageResponse getGarageById(Long id) {
        GarageEntity garage = garageRepository.findById(id)
                .orElseThrow(() ->
                        new ExceptionMessage("Garage not found: " + id, HttpStatus.NOT_FOUND)
                );
        return mapToResponseDto(garage);
    }

    private void mapDtoToEntity(GarageUpdateRequest request, GarageEntity garage
    ) {
        garage.setName(request.name());
        garage.setAddress(request.address());
        garage.setTelephone(request.telephone());
        garage.setEmail(request.email());
        garage.setHorairesOuverture(mapToEntityHoraires(request.horairesOuverture()));
    }

    private Map<DayOfWeek, List<GarageEntity.OpeningTime>> mapToEntityHoraires(Map<DayOfWeek, List<GarageEntity.OpeningTime>> entityMap) {
        return entityMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream()
                                .map(t -> new GarageEntity.OpeningTime(t.getStartTime(), t.getEndTime()))
                                .toList()
                ));
    }

    private GarageResponse mapToResponseDto(GarageEntity g) {
        return new GarageResponse(
                g.getId(),
                g.getName(),
                g.getAddress(),
                g.getTelephone(),
                g.getEmail(),
                g.getHorairesOuverture()
        );
    }

    public Page<GarageResponse> garageList(Pageable pageable) {
        return garageRepository.findAll(pageable).map(this::mapToResponseDto);
    }

    public void delete(Long id) {
        if (!garageRepository.existsById(id)) {
            throw new ExceptionMessage("Garage not found: " + id, HttpStatus.NOT_FOUND);
        }
        garageRepository.deleteById(id);
    }
}
