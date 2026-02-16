package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.RealtyOfferType;
import com.example.realty_assignment.entity.RealtyType;
import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.RealtyOfferTypeRepository;
import com.example.realty_assignment.repository.RealtyRepository;
import com.example.realty_assignment.repository.RealtyTypeRepository;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/seller")
public class SellerPropertyController {

    private final RealtyRepository realtyRepository;
    private final RealtyTypeRepository realtyTypeRepository;
    private final RealtyOfferTypeRepository realtyOfferTypeRepository;
    private final UserRepository userRepository;

    public SellerPropertyController(RealtyRepository realtyRepository,
                                    RealtyTypeRepository realtyTypeRepository,
                                    RealtyOfferTypeRepository realtyOfferTypeRepository,
                                    UserRepository userRepository) {
        this.realtyRepository = realtyRepository;
        this.realtyTypeRepository = realtyTypeRepository;
        this.realtyOfferTypeRepository = realtyOfferTypeRepository;
        this.userRepository = userRepository;
    }

    // List seller's properties
    @GetMapping("/properties")
    public String listSellerProperties(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get only properties where seller_id matches current user
        List<Realty> myProperties = realtyRepository.findAll().stream()
                .filter(r -> r.getSeller() != null && r.getSeller().getId().equals(seller.getId()))
                .toList();

        model.addAttribute("properties", myProperties);
        model.addAttribute("currentUser", seller);
        return "seller/properties";
    }

    // Show add property form
    @GetMapping("/properties/add")
    public String showAddForm(Model model) {
        model.addAttribute("realty", new Realty());
        model.addAttribute("realtyTypes", realtyTypeRepository.findAll());
        model.addAttribute("realtyOfferTypes", realtyOfferTypeRepository.findAll());
        return "seller/property-add";
    }

    // Save new property
    @PostMapping("/properties/save")
    public String saveProperty(@ModelAttribute Realty realty,
                              @RequestParam("realtyTypeId") Long realtyTypeId,
                              @RequestParam("realtyOfferTypeId") Long realtyOfferTypeId,
                              @AuthenticationPrincipal UserDetails userDetails) {
        
        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        RealtyType realtyType = realtyTypeRepository.findById(realtyTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyType ID"));
        RealtyOfferType offerType = realtyOfferTypeRepository.findById(realtyOfferTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyOfferType ID"));

        realty.setRealtyType(realtyType);
        realty.setRealtyOfferType(offerType);
        realty.setSeller(seller);  // Set seller as current user

        realtyRepository.save(realty);
        return "redirect:/seller/properties";
    }

    // Show edit form
    @GetMapping("/properties/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        Realty realty = realtyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid property ID: " + id));

        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Security check: only allow editing own properties
        if (realty.getSeller() == null || !realty.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Access denied: You can only edit your own properties");
        }

        model.addAttribute("realty", realty);
        model.addAttribute("realtyTypes", realtyTypeRepository.findAll());
        model.addAttribute("realtyOfferTypes", realtyOfferTypeRepository.findAll());
        return "seller/property-edit";
    }

    // Update property
    @PostMapping("/properties/update/{id}")
    public String updateProperty(@PathVariable("id") Long id,
                                @ModelAttribute Realty realty,
                                @RequestParam("realtyTypeId") Long realtyTypeId,
                                @RequestParam("realtyOfferTypeId") Long realtyOfferTypeId,
                                @AuthenticationPrincipal UserDetails userDetails) {
        
        Realty existing = realtyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid property ID: " + id));

        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Security check
        if (existing.getSeller() == null || !existing.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Access denied: You can only edit your own properties");
        }

        RealtyType realtyType = realtyTypeRepository.findById(realtyTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyType ID"));
        RealtyOfferType offerType = realtyOfferTypeRepository.findById(realtyOfferTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyOfferType ID"));

        existing.setTitle(realty.getTitle());
        existing.setPriceUsd(realty.getPriceUsd());
        existing.setArea(realty.getArea());
        existing.setComments(realty.getComments());
        existing.setRealtyType(realtyType);
        existing.setRealtyOfferType(offerType);

        realtyRepository.save(existing);
        return "redirect:/seller/properties";
    }

    // Delete property
    @GetMapping("/properties/delete/{id}")
    public String deleteProperty(@PathVariable("id") Long id,
                                @AuthenticationPrincipal UserDetails userDetails) {
        Realty realty = realtyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid property ID: " + id));

        User seller = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Security check
        if (realty.getSeller() == null || !realty.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Access denied: You can only delete your own properties");
        }

        realtyRepository.delete(realty);
        return "redirect:/seller/properties";
    }
}
