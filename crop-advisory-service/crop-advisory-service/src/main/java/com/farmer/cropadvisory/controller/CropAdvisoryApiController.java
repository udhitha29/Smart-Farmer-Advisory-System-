package com.farmer.cropadvisory.controller;

import com.farmer.cropadvisory.model.CropAdvisory;
import com.farmer.cropadvisory.service.CropAdvisoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crop/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class CropAdvisoryApiController {

    private final CropAdvisoryService service;

    // Get all advisories
    @GetMapping
    public List<CropAdvisory> getAll() {
        return service.getAllAdvisories();
    }

    // Get by farmer ID — called by React and profit-analysis-service
    @GetMapping("/farmer/{farmerId}")
    public List<CropAdvisory> getByFarmerId(@PathVariable Long farmerId) {
        return service.getByFarmerId(farmerId);
    }

    // Get all — alternate endpoint
    @GetMapping("/farmer/all")
    public List<CropAdvisory> getAllAdvisories() {
        return service.getAllAdvisories();
    }

    // Get single advisory
    @GetMapping("/{id}")
    public CropAdvisory getById(@PathVariable Long id) {
        return service.getById(id)
                .orElseThrow(() -> new RuntimeException("Advisory not found"));
    }

    // Health check — used by React Dashboard
    @GetMapping("/health")
    public String health() {
        return "Crop Advisory Service is UP!";
    }
}