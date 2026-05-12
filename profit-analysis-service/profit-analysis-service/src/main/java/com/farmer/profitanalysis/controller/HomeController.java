package com.farmer.profitanalysis.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/profit/dashboard";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Profit Analysis Service is UP!";
    }
}