package com.example.realty_assignment.controller;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.RealtyRequest;
import com.example.realty_assignment.entity.User;
import com.example.realty_assignment.repository.RealtyRepository;
import com.example.realty_assignment.repository.RealtyRequestRepository;
import com.example.realty_assignment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RealtyRepository realtyRepository;
    private final RealtyRequestRepository realtyRequestRepository;

    public AdminUserController(UserRepository userRepository, 
                              PasswordEncoder passwordEncoder,
                              RealtyRepository realtyRepository,
                              RealtyRequestRepository realtyRequestRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.realtyRepository = realtyRepository;
        this.realtyRequestRepository = realtyRequestRepository;
    }

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin/user-management";
    }

    @PostMapping("/block/{id}")
    public String blockUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setBlocked(true);
        userRepository.save(user);
        
        redirectAttributes.addFlashAttribute("success", "User '" + user.getUsername() + "' has been blocked successfully!");
        return "redirect:/admin/users";
    }

    @PostMapping("/unblock/{id}")
    public String unblockUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setBlocked(false);
        userRepository.save(user);
        
        redirectAttributes.addFlashAttribute("success", "User '" + user.getUsername() + "' has been unblocked successfully!");
        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String username = user.getUsername();
        String role = user.getRole();
        
        try {
            // If user is a SELLER, delete all their properties and related requests
            if ("SELLER".equals(role)) {
                // Find all properties owned by this seller
                List<Realty> sellerProperties = realtyRepository.findBySeller(user);
                
                // Delete all requests for those properties first
                for (Realty property : sellerProperties) {
                    List<RealtyRequest> requests = realtyRequestRepository.findByRealty(property);
                    realtyRequestRepository.deleteAll(requests);
                }
                
                // Delete all seller's properties
                realtyRepository.deleteAll(sellerProperties);
            }
            
            // If user is a BUYER, delete all their requests
            if ("BUYER".equals(role)) {
                List<RealtyRequest> buyerRequests = realtyRequestRepository.findByBuyer(user);
                realtyRequestRepository.deleteAll(buyerRequests);
            }
            
            // Finally delete the user
            userRepository.delete(user);
            
            redirectAttributes.addFlashAttribute("success", "User '" + username + "' and all related data deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    @GetMapping("/add")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", User.Role.values());
        return "admin/user-add";
    }

    @PostMapping("/add")
    public String addUser(@ModelAttribute User user, 
                         @RequestParam("plainPassword") String plainPassword,
                         @RequestParam(value = "isAdmin", required = false) String isAdmin,
                         RedirectAttributes redirectAttributes) {
        
        // Check if username already exists
        if (userRepository.findByUsernameIgnoreCase(user.getUsername().toLowerCase()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Username already exists!");
            return "redirect:/admin/users/add";
        }
        
        // Encode password
        user.setPassword(passwordEncoder.encode(plainPassword));
        user.setCreatedOn(new Date());
        user.setBlocked(false);
        
        // If admin role, set admin password
        if (user.getRoleEnum() == User.Role.ADMIN) {
            user.setAdminPassword("1381");
        }
        
        // Set adminUser field for backward compatibility
        user.setAdminUser(user.getRoleEnum() == User.Role.ADMIN ? "Y" : "N");
        
        userRepository.save(user);
        
        redirectAttributes.addFlashAttribute("success", "User '" + user.getUsername() + "' has been created successfully!");
        return "redirect:/admin/users";
    }
}
