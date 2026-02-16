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

@Controller
@RequestMapping("/realty")
public class RealtyController {

    private final RealtyRepository realtyRepo;
    private final RealtyTypeRepository realtyTypeRepo;
    private final RealtyOfferTypeRepository realtyOfferTypeRepo;
    private final UserRepository userRepository;

    public RealtyController(RealtyRepository realtyRepo,
                            RealtyTypeRepository realtyTypeRepo,
                            RealtyOfferTypeRepository realtyOfferTypeRepo,
                            UserRepository userRepository) {
        this.realtyRepo = realtyRepo;
        this.realtyTypeRepo = realtyTypeRepo;
        this.realtyOfferTypeRepo = realtyOfferTypeRepo;
        this.userRepository = userRepository;
    }

    // List all properties
    @GetMapping
    public String listRealty(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("realtyList", realtyRepo.findAll());
        
        // Pass current user for role-based UI
        if (userDetails != null) {
            User currentUser = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                    .orElse(null);
            model.addAttribute("currentUser", currentUser);
        }
        
        return "realty-list";
    }

    // Show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("realty", new Realty());
        model.addAttribute("realtyTypes", realtyTypeRepo.findAll());
        model.addAttribute("realtyOfferTypes", realtyOfferTypeRepo.findAll());
        return "realty-add";
    }

    // Save new property
    @PostMapping("/save")
    public String saveRealty(
            @RequestParam(value = "realtyTypeId") Long realtyTypeId,
            @RequestParam(value = "realtyOfferTypeId") Long realtyOfferTypeId,
            @ModelAttribute Realty realty,
            @AuthenticationPrincipal UserDetails userDetails) {

        // Fetch actual entities from DB
        RealtyType realtyType = realtyTypeRepo.findById(realtyTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyType ID"));
        RealtyOfferType offerType = realtyOfferTypeRepo.findById(realtyOfferTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyOfferType ID"));

        // Set seller if user is a SELLER
        User currentUser = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (currentUser.getRoleEnum() == User.Role.SELLER) {
            realty.setSeller(currentUser);
        }

        // Set them to the Realty object
        realty.setRealtyType(realtyType);
        realty.setRealtyOfferType(offerType);

        // Save
        realtyRepo.save(realty);

        return "redirect:/realty";
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Realty realty = realtyRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Realty ID: " + id));

        // Check if seller owns this property
        User currentUser = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (currentUser.getRoleEnum() == User.Role.SELLER) {
            if (realty.getSeller() == null || !realty.getSeller().getId().equals(currentUser.getId())) {
                throw new RuntimeException("Access denied: You can only edit your own properties");
            }
        }

        model.addAttribute("realty", realty);
        model.addAttribute("realtyTypes", realtyTypeRepo.findAll());
        model.addAttribute("realtyOfferTypes", realtyOfferTypeRepo.findAll());
        return "realty-edit";
    }


    // Update property
    @PostMapping("/update/{id}")
    public String updateRealty(
            @PathVariable(value = "id") Long id,
            @RequestParam(value = "realtyTypeId") Long realtyTypeId,
            @RequestParam(value = "realtyOfferTypeId") Long realtyOfferTypeId,
            @ModelAttribute Realty realty) {

        Realty existing = realtyRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Realty ID: " + id));

        RealtyType realtyType = realtyTypeRepo.findById(realtyTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyType ID"));

        RealtyOfferType offerType = realtyOfferTypeRepo.findById(realtyOfferTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid RealtyOfferType ID"));

        existing.setTitle(realty.getTitle());
        existing.setPriceUsd(realty.getPriceUsd());
        existing.setArea(realty.getArea());
        existing.setComments(realty.getComments());
        existing.setRealtyType(realtyType);
        existing.setRealtyOfferType(offerType);

        realtyRepo.save(existing);

        return "redirect:/realty";
    }


    // Delete property
    @GetMapping("/delete/{id}")
    public String deleteRealty(@PathVariable("id") Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Realty realty = realtyRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Realty ID: " + id));
        
        // Check if seller owns this property
        User currentUser = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (currentUser.getRoleEnum() == User.Role.SELLER) {
            if (realty.getSeller() == null || !realty.getSeller().getId().equals(currentUser.getId())) {
                throw new RuntimeException("Access denied: You can only delete your own properties");
            }
        }
        
        realtyRepo.delete(realty);
        return "redirect:/realty";
    }
    
}
