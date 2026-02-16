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
@RequestMapping("/seller")
public class SellerDashboardController {

    private final RealtyRequestService requestService;
    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public SellerDashboardController(RealtyRequestService requestService, 
                                    RealtyRepository realtyRepository, 
                                    UserRepository userRepository) {
        this.requestService = requestService;
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String sellerDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get requests for properties owned by this seller
        List<RealtyRequest> requests = requestService.getRequestsBySeller(seller);
        
        // Get properties owned by this seller
        List<Realty> properties = realtyRepository.findAll().stream()
                .filter(r -> r.getSeller() != null && r.getSeller().getId().equals(seller.getId()))
                .toList();
        
        model.addAttribute("user", seller);
        model.addAttribute("requests", requests);
        model.addAttribute("properties", properties);
        model.addAttribute("totalProperties", properties.size());
        model.addAttribute("totalRequests", requests.size());
        model.addAttribute("pendingRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.PENDING).count());
        
        return "seller-dashboard";
    }
}
