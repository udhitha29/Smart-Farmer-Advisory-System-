package com.farmer.weatheradvisory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/weather")
@CrossOrigin(origins = "http://localhost:3000")
public class WeatherController {

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalStates", 10);
        model.addAttribute("totalSeasons", 3);
        return "weather/dashboard";
    }

    @GetMapping("/check")
    public String showForm() {
        return "weather/form";
    }

    @PostMapping("/check")
    public String showResult(
            @RequestParam String season,
            @RequestParam String state,
            Model model) {
        model.addAttribute("season", season);
        model.addAttribute("state", state);
        model.addAttribute("weatherNote", getWeatherNote(season, state));
        model.addAttribute("temperature", getTemperature(season));
        model.addAttribute("humidity", getHumidity(season));
        model.addAttribute("rainfall", getRainfall(season));
        model.addAttribute("farmingTip", getFarmingTip(season));
        return "weather/result";
    }

    // REST API — called by React and crop-advisory-service
    @GetMapping("/api")
    @ResponseBody
    public String getWeatherAdvice(
            @RequestParam String season,
            @RequestParam String state) {
        return getWeatherNote(season, state);
    }

    // Health check — used by React Dashboard
    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Weather Advisory Service is UP on port 8084!";
    }

    @GetMapping
    public String home() {
        return "redirect:/weather/dashboard";
    }

    // ─── Private Helper Methods ──────────────────────────────────────────────

    private String getWeatherNote(String season, String state) {
        String baseNote = "";
        if ("KHARIF".equalsIgnoreCase(season)) {
            baseNote = "Kharif season (June-November): Monsoon rains expected. " +
                       "Ensure proper field drainage. Watch for fungal diseases.";
        } else if ("RABI".equalsIgnoreCase(season)) {
            baseNote = "Rabi season (Nov-April): Cool and dry conditions. " +
                       "Irrigation critical during dry spells. Risk of frost in northern states.";
        } else {
            baseNote = "Zaid/Summer season (March-June): High temperature expected. " +
                       "Ensure adequate irrigation. Choose heat-tolerant varieties.";
        }

        String stateNote = "";
        if (state != null) {
            switch (state) {
                case "Tamil Nadu":
                case "Puducherry":
                    stateNote = " Northeast monsoon active Oct-Dec. Coastal areas may face cyclone risk.";
                    break;
                case "Punjab":
                case "Haryana":
                    stateNote = " Fog expected in winter. Protect crops from frost in Dec-Jan.";
                    break;
                case "Rajasthan":
                    stateNote = " Extreme heat in summer. Use drip irrigation for water conservation.";
                    break;
                case "Karnataka":
                case "Kerala":
                    stateNote = " Heavy rainfall during Southwest monsoon June-September.";
                    break;
                case "Maharashtra":
                    stateNote = " Moderate rainfall in Vidarbha. Good for cotton cultivation.";
                    break;
                case "Uttar Pradesh":
                    stateNote = " Fertile Gangetic plains. Good for wheat and sugarcane.";
                    break;
                default:
                    stateNote = " Monitor local weather from IMD (India Meteorological Department).";
            }
        }
        return baseNote + stateNote;
    }

    private String getTemperature(String season) {
        if ("KHARIF".equalsIgnoreCase(season)) return "25°C - 35°C";
        else if ("RABI".equalsIgnoreCase(season)) return "10°C - 25°C";
        else return "30°C - 45°C";
    }

    private String getHumidity(String season) {
        if ("KHARIF".equalsIgnoreCase(season)) return "70% - 90%";
        else if ("RABI".equalsIgnoreCase(season)) return "40% - 60%";
        else return "20% - 40%";
    }

    private String getRainfall(String season) {
        if ("KHARIF".equalsIgnoreCase(season)) return "600mm - 1200mm";
        else if ("RABI".equalsIgnoreCase(season)) return "50mm - 200mm";
        else return "10mm - 50mm";
    }

    private String getFarmingTip(String season) {
        if ("KHARIF".equalsIgnoreCase(season))
            return "Ensure field bunds are strong to retain water. Apply fungicide during humid periods.";
        else if ("RABI".equalsIgnoreCase(season))
            return "Irrigate at critical growth stages. Use mulching to conserve soil moisture.";
        else
            return "Use shade nets for sensitive crops. Irrigate during early morning or evening.";
    }
}