package com.farmer.cropadvisory.controller;

import com.farmer.cropadvisory.model.CropAdvisory;
import com.farmer.cropadvisory.model.FarmerDTO;
import com.farmer.cropadvisory.service.CropAdvisoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/crop")
@RequiredArgsConstructor
public class CropAdvisoryController {

    private final CropAdvisoryService service;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("advisories", service.getAllAdvisories());
        model.addAttribute("totalAdvisories", service.getTotalAdvisories());
        return "crop/dashboard";
    }

    @GetMapping
    public String listAdvisories(Model model) {
        model.addAttribute("advisories", service.getAllAdvisories());
        return "crop/list";
    }

    @GetMapping("/advisory")
    public String showForm(
            @RequestParam(required = false) Long farmerId,
            Model model) {

        // If farmerId given, pre-fetch farmer details
        if (farmerId != null) {
            FarmerDTO farmer = service.getFarmerFromService(farmerId);
            if (farmer != null) {
                model.addAttribute("farmer", farmer);
            }
        }
        model.addAttribute("farmerId", farmerId);
        return "crop/form";
    }

    @PostMapping("/advisory")
    public String generateAdvisory(
            @RequestParam Long farmerId,
            @RequestParam(required = false, defaultValue = "") String farmerName,
            @RequestParam(required = false, defaultValue = "") String soilType,
            @RequestParam(required = false, defaultValue = "KHARIF") String season,
            @RequestParam(required = false, defaultValue = "") String irrigationType,
            @RequestParam(required = false, defaultValue = "") String state,
            RedirectAttributes redirectAttributes) {

        CropAdvisory advisory = service.generateAdvisory(
                farmerId, farmerName, soilType, season, irrigationType, state);
        redirectAttributes.addFlashAttribute("successMessage", "Advisory generated!");
        return "redirect:/crop/result/" + advisory.getId();
    }

    @GetMapping("/result/{id}")
    public String viewResult(@PathVariable Long id, Model model) {
        CropAdvisory advisory = service.getById(id)
                .orElseThrow(() -> new RuntimeException("Advisory not found"));
        model.addAttribute("advisory", advisory);
        return "crop/result";
    }
}