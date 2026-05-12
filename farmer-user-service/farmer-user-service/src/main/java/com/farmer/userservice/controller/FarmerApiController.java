package com.farmer.userservice.controller;

import com.farmer.userservice.model.Farmer;
import com.farmer.userservice.service.FarmerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/farmers/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class FarmerApiController {

    private final FarmerService farmerService;

    @GetMapping
    public List<Farmer> getAllFarmers() {
        return farmerService.getAllFarmers();
    }

    @GetMapping("/{id}")
    public Farmer getFarmerById(@PathVariable Long id) {
        return farmerService.getFarmerById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
    }

    @GetMapping("/health")
    public String health() {
        return "Farmer User Service is UP!";
    }
}