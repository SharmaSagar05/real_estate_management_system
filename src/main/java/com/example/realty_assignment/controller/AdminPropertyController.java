package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.RealtyRepository;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminPropertyController {

    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public AdminPropertyController(RealtyRepository realtyRepository, UserRepository userRepository) {
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    // Admin - View all properties
    @GetMapping("/properties")
    public String listAllProperties(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Realty> allProperties = realtyRepository.findAll();
        
        model.addAttribute("properties", allProperties);
        model.addAttribute("currentUser", admin);
        return "admin/properties";
    }

    // Admin - Delete any property
    @GetMapping("/properties/delete/{id}")
    public String deleteProperty(@PathVariable("id") Long id) {
        Realty realty = realtyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid property ID: " + id));
        
        realtyRepository.delete(realty);
        return "redirect:/admin/properties";
    }
}
