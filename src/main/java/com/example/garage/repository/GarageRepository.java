package com.example.garage.repository;

import com.example.garage.entity.GarageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GarageRepository extends JpaRepository<GarageEntity, Long> {
}
