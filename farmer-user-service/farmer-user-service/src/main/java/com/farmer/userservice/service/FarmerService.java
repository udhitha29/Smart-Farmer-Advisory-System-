package com.farmer.userservice.service;

import com.farmer.userservice.model.Farmer;
import com.farmer.userservice.repository.FarmerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Optional<Farmer> getFarmerById(Long id) {
        return farmerRepository.findById(id);
    }

    public Farmer saveFarmer(Farmer farmer) {
        return farmerRepository.save(farmer);
    }

    public Farmer updateFarmer(Long id, Farmer updated) {
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found: " + id));
        farmer.setName(updated.getName());
        farmer.setPhone(updated.getPhone());
        farmer.setEmail(updated.getEmail());
        farmer.setState(updated.getState());
        farmer.setDistrict(updated.getDistrict());
        farmer.setLandSizeAcres(updated.getLandSizeAcres());
        farmer.setSoilType(updated.getSoilType());
        farmer.setIrrigationType(updated.getIrrigationType());
        farmer.setCurrentCrop(updated.getCurrentCrop());
        farmer.setVillage(updated.getVillage());
        return farmerRepository.save(farmer);
    }

    public void deleteFarmer(Long id) {
        farmerRepository.deleteById(id);
    }

    public long getTotalFarmers() {
        return farmerRepository.count();
    }
}