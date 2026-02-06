package com.example.garage.repository;

import com.example.garage.entity.AccessoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccessoryRepository extends JpaRepository<AccessoryEntity, Long> {

    Page<AccessoryEntity> findByVehicleId(Long vehicleId, Pageable pageable);
}
