package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.RealtyRepository;
import com.example.realty_assignment.repository.UserRepository;
import com.example.realty_assignment.service.RealtyRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/buyer")
public class BuyerRequestRestController {

    private final RealtyRequestService requestService;
    private final RealtyRepository realtyRepository;
    private final UserRepository userRepository;

    public BuyerRequestRestController(RealtyRequestService requestService,
                                      RealtyRepository realtyRepository,
                                      UserRepository userRepository) {
        this.requestService = requestService;
        this.realtyRepository = realtyRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> submitRequest(
            @RequestParam("realtyId") Long realtyId,
            @RequestParam("requestType") String requestType,
            @RequestParam(value = "comments", required = false) String comments,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            User buyer = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Realty realty = realtyRepository.findById(realtyId)
                    .orElseThrow(() -> new RuntimeException("Property not found"));
            
            requestService.createRequest(realty, buyer, requestType, comments);
            
            response.put("success", true);
            response.put("message", "Request submitted successfully!");
            response.put("propertyTitle", realty.getTitle());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to submit request: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
