package com.farmer.profitanalysis.service;

import com.farmer.profitanalysis.model.CropAdvisoryDTO;
import com.farmer.profitanalysis.model.ProfitAnalysis;
import com.farmer.profitanalysis.repository.ProfitAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfitAnalysisService {

    private final ProfitAnalysisRepository repository;
    private final RestTemplate restTemplate;

    @Value("${crop.service.url:http://localhost:8082}")
    private String cropServiceUrl;

    private static final Map<String, Double> YIELD_PER_ACRE = new HashMap<>();
    private static final Map<String, Double> MARKET_PRICE   = new HashMap<>();

    static {
        YIELD_PER_ACRE.put("Rice",        1600.0);
        YIELD_PER_ACRE.put("Wheat",       1500.0);
        YIELD_PER_ACRE.put("Maize",       1800.0);
        YIELD_PER_ACRE.put("Cotton",       400.0);
        YIELD_PER_ACRE.put("Groundnut",    800.0);
        YIELD_PER_ACRE.put("Soybean",     1000.0);
        YIELD_PER_ACRE.put("Sugarcane",  30000.0);
        YIELD_PER_ACRE.put("Potato",      6000.0);
        YIELD_PER_ACRE.put("Millets",     1200.0);
        YIELD_PER_ACRE.put("Mustard",      700.0);
        YIELD_PER_ACRE.put("Watermelon",  8000.0);
        YIELD_PER_ACRE.put("Barley",      1400.0);

        MARKET_PRICE.put("Rice",       22.0);
        MARKET_PRICE.put("Wheat",      21.0);
        MARKET_PRICE.put("Maize",      18.0);
        MARKET_PRICE.put("Cotton",     65.0);
        MARKET_PRICE.put("Groundnut",  55.0);
        MARKET_PRICE.put("Soybean",    40.0);
        MARKET_PRICE.put("Sugarcane",   3.5);
        MARKET_PRICE.put("Potato",     12.0);
        MARKET_PRICE.put("Millets",    20.0);
        MARKET_PRICE.put("Mustard",    55.0);
        MARKET_PRICE.put("Watermelon",  8.0);
        MARKET_PRICE.put("Barley",     17.0);
    }

    public List<ProfitAnalysis> getAll() {
        return repository.findAll();
    }

    public Optional<ProfitAnalysis> getById(Long id) {
        return repository.findById(id);
    }

    public List<ProfitAnalysis> getByFarmerId(Long farmerId) {
        return repository.findByFarmerId(farmerId);
    }

    public long getTotalAnalyses() {
        return repository.count();
    }

    // Fetch latest crop advisory from crop-advisory-service
    public CropAdvisoryDTO getLatestAdvisory(Long farmerId) {
        try {
            String url = cropServiceUrl + "/crop/api/farmer/" + farmerId;
            System.out.println("Calling crop service: " + url);
            CropAdvisoryDTO[] advisories = restTemplate.getForObject(url, CropAdvisoryDTO[].class);
            if (advisories != null && advisories.length > 0) {
                System.out.println("Advisory fetched: " + advisories[advisories.length - 1].getRecommendedCrop());
                return advisories[advisories.length - 1];
            }
        } catch (Exception e) {
            System.out.println("Could not fetch advisory: " + e.getMessage());
        }
        return null;
    }

    public ProfitAnalysis calculate(Long farmerId, String farmerName,
                                     String cropName, Double landSizeAcres,
                                     Double seedCost, Double fertilizerCost,
                                     Double pesticidesAndLabourCost,
                                     Double irrigationCost, Double otherCost) {

        // Auto fetch crop name from crop-advisory-service
        CropAdvisoryDTO advisory = getLatestAdvisory(farmerId);
        if (advisory != null) {
            if (cropName == null || cropName.isEmpty()) {
                cropName = advisory.getRecommendedCrop();
            }
            if (farmerName == null || farmerName.isEmpty()) {
                farmerName = advisory.getFarmerName();
            }
        }

        double totalCost       = seedCost + fertilizerCost +
                                  pesticidesAndLabourCost + irrigationCost + otherCost;
        double yieldPerAcre    = YIELD_PER_ACRE.getOrDefault(cropName, 1000.0);
        double pricePerKg      = MARKET_PRICE.getOrDefault(cropName, 20.0);
        double expectedYieldKg = yieldPerAcre * landSizeAcres;
        double grossRevenue    = expectedYieldKg * pricePerKg;
        double netProfit       = grossRevenue - totalCost;
        double profitPerAcre   = netProfit / landSizeAcres;

        String status;
        String remarks;
        if (netProfit > 5000) {
            status  = "PROFITABLE";
            remarks = "Good margin! Consider expanding acreage next season.";
        } else if (netProfit >= 0) {
            status  = "BREAK-EVEN";
            remarks = "Barely covering costs. Try reducing input costs or switch crop.";
        } else {
            status  = "LOSS";
            remarks = "Projected loss. Consider crop insurance and reduce input expenses.";
        }

        ProfitAnalysis analysis = ProfitAnalysis.builder()
                .farmerId(farmerId)
                .farmerName(farmerName)
                .cropName(cropName)
                .landSizeAcres(landSizeAcres)
                .seedCost(seedCost)
                .fertilizerCost(fertilizerCost)
                .pesticidesAndLabourCost(pesticidesAndLabourCost)
                .irrigationCost(irrigationCost)
                .otherCost(otherCost)
                .totalCost(totalCost)
                .expectedYieldKg(expectedYieldKg)
                .marketPricePerKg(pricePerKg)
                .grossRevenue(grossRevenue)
                .netProfit(netProfit)
                .profitPerAcre(profitPerAcre)
                .profitabilityStatus(status)
                .analysisDate(LocalDate.now().toString())
                .remarks(remarks)
                .build();

        return repository.save(analysis);
    }
}