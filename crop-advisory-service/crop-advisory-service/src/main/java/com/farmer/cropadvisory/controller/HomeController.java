package com.farmer.cropadvisory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/crop/dashboard";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Crop Advisory Service is UP!";
    }
}