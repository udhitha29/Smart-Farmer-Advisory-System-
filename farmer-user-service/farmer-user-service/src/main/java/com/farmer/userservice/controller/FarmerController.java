package com.farmer.userservice.controller;

import com.farmer.userservice.model.Farmer;
import com.farmer.userservice.service.FarmerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/farmers")
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("farmers", farmerService.getAllFarmers());
        model.addAttribute("totalFarmers", farmerService.getTotalFarmers());
        return "farmer/dashboard";
    }

    @GetMapping
    public String listFarmers(Model model) {
        model.addAttribute("farmers", farmerService.getAllFarmers());
        return "farmer/list";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("farmer", new Farmer());
        model.addAttribute("soilTypes", Farmer.SoilType.values());
        model.addAttribute("irrigationTypes", Farmer.IrrigationType.values());
        return "farmer/register";
    }

    @PostMapping("/register")
    public String registerFarmer(@ModelAttribute("farmer") Farmer farmer,
                                  RedirectAttributes redirectAttributes) {
        farmerService.saveFarmer(farmer);
        redirectAttributes.addFlashAttribute("successMessage", "Farmer registered successfully!");
        return "redirect:/farmers/dashboard";
    }

    @GetMapping("/{id}")
    public String viewFarmer(@PathVariable Long id, Model model) {
        Farmer farmer = farmerService.getFarmerById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        model.addAttribute("farmer", farmer);
        return "farmer/profile";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Farmer farmer = farmerService.getFarmerById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        model.addAttribute("farmer", farmer);
        model.addAttribute("soilTypes", Farmer.SoilType.values());
        model.addAttribute("irrigationTypes", Farmer.IrrigationType.values());
        return "farmer/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateFarmer(@PathVariable Long id,
                                @ModelAttribute("farmer") Farmer farmer,
                                RedirectAttributes redirectAttributes) {
        farmerService.updateFarmer(id, farmer);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated!");
        return "redirect:/farmers/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteFarmer(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        farmerService.deleteFarmer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Farmer deleted.");
        return "redirect:/farmers";
    }
}