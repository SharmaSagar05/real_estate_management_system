package com.example.realty_assignment.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/custom-login";
    }

    @GetMapping("/home")
    public String home() {
        return "redirect:/custom-login";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile"; // renders profile.html (optional)
    }
}
