package com.example.garage.repository;

import com.example.garage.entity.VehicleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, Long> {

    long countByGarageId(Long garageId);

    Page<VehicleEntity> findByGarageId(Long garageId, Pageable pageable);

    Page<VehicleEntity> findByBrandIgnoreCase(String brand, Pageable pageable);
}
