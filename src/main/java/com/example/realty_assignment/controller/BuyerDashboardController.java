package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.Realty;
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
@RequestMapping("/buyer")
public class BuyerDashboardController {

    private final RealtyRequestService requestService;
    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public BuyerDashboardController(RealtyRequestService requestService, 
                                   RealtyRepository realtyRepository, 
                                   UserRepository userRepository) {
        this.requestService = requestService;
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String buyerDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User buyer = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get requests submitted by this buyer
        List<RealtyRequest> requests = requestService.getRequestsByBuyer(buyer);
        
        // Get all available properties for browsing
        List<Realty> properties = realtyRepository.findAll();
        
        model.addAttribute("user", buyer);
        model.addAttribute("requests", requests);
        model.addAttribute("properties", properties);
        model.addAttribute("totalRequests", requests.size());
        model.addAttribute("pendingRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.PENDING).count());
        model.addAttribute("approvedRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.APPROVED).count());
        
        return "buyer-dashboard";
    }
    
    @GetMapping("/home")
    public String viewProperties(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // Get all available properties for browsing
        List<Realty> properties = realtyRepository.findAll();
        
        model.addAttribute("properties", properties);
        
        return "buyer/home";
    }
}
