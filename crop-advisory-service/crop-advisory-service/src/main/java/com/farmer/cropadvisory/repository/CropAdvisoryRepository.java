package com.farmer.cropadvisory.repository;

import com.farmer.cropadvisory.model.CropAdvisory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CropAdvisoryRepository extends JpaRepository<CropAdvisory, Long> {
    List<CropAdvisory> findByFarmerId(Long farmerId);
    List<CropAdvisory> findBySoilType(String soilType);
}