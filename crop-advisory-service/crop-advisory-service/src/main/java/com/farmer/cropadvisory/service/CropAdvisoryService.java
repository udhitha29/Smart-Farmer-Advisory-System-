package com.farmer.cropadvisory.service;

import com.farmer.cropadvisory.model.CropAdvisory;
import com.farmer.cropadvisory.model.FarmerDTO;
import com.farmer.cropadvisory.repository.CropAdvisoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CropAdvisoryService {

    private final CropAdvisoryRepository repository;
    private final RestTemplate restTemplate;

    @Value("${farmer.service.url:http://localhost:8081}")
    private String farmerServiceUrl;

    @Value("${weather.service.url:http://localhost:8084}")
    private String weatherServiceUrl;

    public List<CropAdvisory> getAllAdvisories() {
        return repository.findAll();
    }

    public List<CropAdvisory> getByFarmerId(Long farmerId) {
        return repository.findByFarmerId(farmerId);
    }

    public Optional<CropAdvisory> getById(Long id) {
        return repository.findById(id);
    }

    public long getTotalAdvisories() {
        return repository.count();
    }

    // Calls farmer-user-service to get farmer details
    public FarmerDTO getFarmerFromService(Long farmerId) {
        try {
            String url = farmerServiceUrl + "/farmers/api/" + farmerId;
            System.out.println("Calling farmer service: " + url);
            FarmerDTO farmer = restTemplate.getForObject(url, FarmerDTO.class);
            System.out.println("Farmer fetched: " + (farmer != null ? farmer.getName() : "null"));
            return farmer;
        } catch (Exception e) {
            System.out.println("Could not fetch farmer: " + e.getMessage());
            return null;
        }
    }

    // Calls weather-advisory-service to get weather advice
    public String getWeatherFromService(String season, String state) {
        try {
            String url = weatherServiceUrl + "/weather/api?season=" + season + "&state=" + state;
            System.out.println("Calling weather service: " + url);
            String weather = restTemplate.getForObject(url, String.class);
            System.out.println("Weather fetched: " + weather);
            return weather;
        } catch (Exception e) {
            System.out.println("Could not fetch weather: " + e.getMessage());
            return weatherNote(season);
        }
    }

    public CropAdvisory generateAdvisory(Long farmerId, String farmerName,
                                          String soilType, String season,
                                          String irrigationType, String state) {

        // Fetch farmer details from farmer-user-service
        FarmerDTO farmer = getFarmerFromService(farmerId);
        if (farmer != null) {
            farmerName     = farmer.getName();
            if (farmer.getSoilType() != null && !farmer.getSoilType().isEmpty())
                soilType       = farmer.getSoilType();
            if (farmer.getState() != null && !farmer.getState().isEmpty())
                state          = farmer.getState();
            if (farmer.getIrrigationType() != null && !farmer.getIrrigationType().isEmpty())
                irrigationType = farmer.getIrrigationType();
        }

        String recommendedCrop = recommendCrop(soilType, season);
        String alternativeCrop = alternativeCrop(soilType, season);
        String fertilizer      = fertilizerAdvice(recommendedCrop);
        String pesticide       = pesticideAdvice(recommendedCrop);
        String scheme          = govtScheme(state, recommendedCrop);

        // Fetch weather from weather-advisory-service
        String weather = getWeatherFromService(season, state);

        CropAdvisory advisory = CropAdvisory.builder()
                .farmerId(farmerId)
                .farmerName(farmerName)
                .soilType(soilType)
                .season(season)
                .irrigationType(irrigationType)
                .state(state)
                .recommendedCrop(recommendedCrop)
                .alternativeCrop(alternativeCrop)
                .fertilizerSuggestion(fertilizer)
                .pesticideAdvice(pesticide)
                .govtScheme(scheme)
                .weatherNote(weather)
                .advisoryDate(LocalDate.now().toString())
                .status("ACTIVE")
                .build();

        return repository.save(advisory);
    }

    private String recommendCrop(String soilType, String season) {
        if (soilType == null) soilType = "";
        if (season == null) season = "";
        switch (soilType.toUpperCase()) {
            case "BLACK":    return season.equalsIgnoreCase("KHARIF") ? "Cotton"     : "Wheat";
            case "RED":      return season.equalsIgnoreCase("KHARIF") ? "Groundnut"  : "Millets";
            case "SANDY":    return season.equalsIgnoreCase("KHARIF") ? "Watermelon" : "Mustard";
            case "CLAY":     return season.equalsIgnoreCase("KHARIF") ? "Rice"       : "Barley";
            case "ALLUVIAL": return season.equalsIgnoreCase("KHARIF") ? "Rice"       : "Wheat";
            default:         return season.equalsIgnoreCase("KHARIF") ? "Maize"      : "Potato";
        }
    }

    private String alternativeCrop(String soilType, String season) {
        if (soilType == null) soilType = "";
        if (season == null) season = "";
        switch (soilType.toUpperCase()) {
            case "BLACK":    return season.equalsIgnoreCase("KHARIF") ? "Soybean"   : "Gram";
            case "RED":      return season.equalsIgnoreCase("KHARIF") ? "Sesame"    : "Sunflower";
            case "SANDY":    return season.equalsIgnoreCase("KHARIF") ? "Bajra"     : "Lentil";
            case "CLAY":     return season.equalsIgnoreCase("KHARIF") ? "Jute"      : "Mustard";
            case "ALLUVIAL": return season.equalsIgnoreCase("KHARIF") ? "Sugarcane" : "Peas";
            default:         return season.equalsIgnoreCase("KHARIF") ? "Sorghum"   : "Chickpea";
        }
    }

    private String fertilizerAdvice(String crop) {
        switch (crop) {
            case "Rice":      return "Apply Urea 120 kg/ha + DAP 60 kg/ha at sowing. Top-dress Urea after 30 days.";
            case "Wheat":     return "Basal dose DAP 100 kg/ha + MOP 50 kg/ha. Apply Urea 65 kg/ha at first irrigation.";
            case "Cotton":    return "Apply FYM 10 t/ha before sowing. NPK 120:60:60 kg/ha. Split urea in 3 doses.";
            case "Maize":     return "Apply NPK 150:75:40 kg/ha. Half nitrogen at sowing, rest after knee-high stage.";
            case "Groundnut": return "Apply Gypsum 500 kg/ha + SSP 375 kg/ha. Low nitrogen needed.";
            default:          return "Apply well-decomposed FYM 5-10 t/ha. Use balanced NPK as per soil test.";
        }
    }

    private String pesticideAdvice(String crop) {
        switch (crop) {
            case "Rice":   return "Monitor for Brown Plant Hopper. Use Chlorpyrifos for stem borers.";
            case "Wheat":  return "Watch for Aphids - use Imidacloprid. Treat seed with Thiram for smut.";
            case "Cotton": return "Use pheromone traps for Pink Bollworm. Apply Spinosad for Thrips.";
            default:       return "Follow Integrated Pest Management (IPM). Use neem-based pesticides.";
        }
    }

    private String govtScheme(String state, String crop) {
        String schemes = "PM-KISAN: Rs.6000/year direct benefit. ";
        schemes += "PM Fasal Bima Yojana: Crop insurance for " + crop + ". ";
        schemes += "Kisan Credit Card: Crop loan up to Rs.3 Lakh at 4% per annum.";
        return schemes;
    }

    private String weatherNote(String season) {
        if ("KHARIF".equalsIgnoreCase(season))
            return "Kharif season (June-November): Expect monsoon rains. Ensure proper field drainage.";
        else if ("RABI".equalsIgnoreCase(season))
            return "Rabi season (Nov-April): Cool and dry. Irrigation critical during dry spells.";
        else
            return "Zaid/Summer season (March-June): High temperature. Ensure adequate irrigation.";
    }
}