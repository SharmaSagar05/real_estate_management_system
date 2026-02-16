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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class RealtyRequestController {

    private final RealtyRequestService requestService;
    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public RealtyRequestController(RealtyRequestService requestService, 
                                   RealtyRepository realtyRepository, 
                                   UserRepository userRepository) {
        this.requestService = requestService;
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/request/submit")
    public String submitRequest(@RequestParam("realtyId") Long realtyId,
                               @RequestParam("requestType") String requestType,
                               @RequestParam(value = "comments", required = false) String comments,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        
        User buyer = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Realty realty = realtyRepository.findById(realtyId)
                .orElseThrow(() -> new RuntimeException("Realty not found"));
        
        requestService.createRequest(realty, buyer, requestType, comments);
        
        // Reload data and return view directly to prevent flicker
        List<RealtyRequest> requests = requestService.getRequestsByBuyer(buyer);
        List<Realty> properties = realtyRepository.findAll();
        
        model.addAttribute("user", buyer);
        model.addAttribute("requests", requests);
        model.addAttribute("properties", properties);
        model.addAttribute("totalRequests", requests.size());
        model.addAttribute("pendingRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.PENDING).count());
        model.addAttribute("approvedRequests", requests.stream()
                .filter(r -> r.getStatus() == RealtyRequest.RequestStatus.APPROVED).count());
        model.addAttribute("success", true);
        
        return "buyer-dashboard";
    }

    @PostMapping("/buyer/request")
    public String sendRequest(@RequestParam("realtyId") Long realtyId,
                             @RequestParam("requestType") String requestType,
                             @RequestParam(value = "comments", required = false) String comments,
                             @AuthenticationPrincipal UserDetails userDetails) {
        
        User buyer = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Realty realty = realtyRepository.findById(realtyId)
                .orElseThrow(() -> new RuntimeException("Realty not found"));
        
        requestService.createRequest(realty, buyer, requestType, comments);
        
        return "redirect:/buyer/home?success=true";
    }
    
    @PostMapping("/request/approve/{id}")
    public String approveRequest(@PathVariable("id") Long id, 
                                 @AuthenticationPrincipal UserDetails userDetails) {
        requestService.approveRequest(id);
        
        User user = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getRoleEnum() == User.Role.ADMIN) {
            return "redirect:/admin/dashboard";
        } else {
            return "redirect:/seller/dashboard";
        }
    }

    @PostMapping("/request/reject/{id}")
    public String rejectRequest(@PathVariable("id") Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {
        requestService.rejectRequest(id);
        
        User user = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getRoleEnum() == User.Role.ADMIN) {
            return "redirect:/admin/dashboard";
        } else {
            return "redirect:/seller/dashboard";
        }
    }
}
