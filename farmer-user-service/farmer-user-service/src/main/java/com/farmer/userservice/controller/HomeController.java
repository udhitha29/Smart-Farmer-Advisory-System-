package com.farmer.userservice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/farmers/dashboard";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Farmer User Service is UP!";
    }
}