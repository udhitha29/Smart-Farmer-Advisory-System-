package com.farmer.profitanalysis.controller;

import com.farmer.profitanalysis.model.CropAdvisoryDTO;
import com.farmer.profitanalysis.model.ProfitAnalysis;
import com.farmer.profitanalysis.service.ProfitAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/profit")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ProfitAnalysisController {

    private final ProfitAnalysisService service;

    // ─── UI Endpoints ───────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("analyses", service.getAll());
        model.addAttribute("totalAnalyses", service.getTotalAnalyses());
        return "profit/dashboard";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("analyses", service.getAll());
        return "profit/list";
    }

    @GetMapping("/calculate")
    public String showForm(
            @RequestParam(required = false) Long farmerId,
            Model model) {
        if (farmerId != null) {
            CropAdvisoryDTO advisory = service.getLatestAdvisory(farmerId);
            if (advisory != null) {
                model.addAttribute("advisory", advisory);
            }
        }
        model.addAttribute("farmerId", farmerId);
        return "profit/form";
    }

    @PostMapping("/calculate")
    public String calculate(
            @RequestParam Long farmerId,
            @RequestParam(required = false, defaultValue = "") String farmerName,
            @RequestParam(required = false, defaultValue = "") String cropName,
            @RequestParam Double landSizeAcres,
            @RequestParam Double seedCost,
            @RequestParam Double fertilizerCost,
            @RequestParam Double pesticidesAndLabourCost,
            @RequestParam Double irrigationCost,
            @RequestParam Double otherCost,
            RedirectAttributes redirectAttributes) {

        ProfitAnalysis result = service.calculate(
                farmerId, farmerName, cropName, landSizeAcres,
                seedCost, fertilizerCost, pesticidesAndLabourCost,
                irrigationCost, otherCost);

        redirectAttributes.addFlashAttribute("successMessage", "Profit analysis completed!");
        return "redirect:/profit/result/" + result.getId();
    }

    @GetMapping("/result/{id}")
    public String viewResult(@PathVariable Long id, Model model) {
        ProfitAnalysis analysis = service.getById(id)
                .orElseThrow(() -> new RuntimeException("Analysis not found"));
        model.addAttribute("analysis", analysis);
        return "profit/result";
    }

    // ─── REST API Endpoints (called by React) ────────────────────────────────

    @GetMapping("/api")
    @ResponseBody
    public List<ProfitAnalysis> getAllApi() {
        return service.getAll();
    }

    @GetMapping("/api/farmer/{farmerId}")
    @ResponseBody
    public List<ProfitAnalysis> getByFarmerApi(@PathVariable Long farmerId) {
        return service.getByFarmerId(farmerId);
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    public ProfitAnalysis getByIdApi(@PathVariable Long id) {
        return service.getById(id)
                .orElseThrow(() -> new RuntimeException("Analysis not found"));
    }

    @GetMapping("/api/health")
    @ResponseBody
    public String health() {
        return "Profit Analysis Service is UP!";
    }
}