package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.RealtyRequest;
import com.example.realty_assignment.repository.RealtyRepository;
import com.example.realty_assignment.service.RealtyRequestService;
import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final RealtyRequestService requestService;
    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public AdminDashboardController(RealtyRequestService requestService, 
                                   RealtyRepository realtyRepository, 
                                   UserRepository userRepository) {
        this.requestService = requestService;
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User admin = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get all requests for admin
        List<RealtyRequest> requests = requestService.getAllRequests();
        
        model.addAttribute("user", admin);
        model.addAttribute("requests", requests);
        model.addAttribute("totalRequests", requests.size());
        model.addAttribute("pendingRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.PENDING).count());
        model.addAttribute("totalProperties", realtyRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        
        return "admin-dashboard";
    }
}
