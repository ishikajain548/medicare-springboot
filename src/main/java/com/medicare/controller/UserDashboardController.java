package com.medicare.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.Order;
import com.medicare.entity.User;
import com.medicare.repository.OrderRepository;
import com.medicare.repository.PrescriptionUploadRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.PrescriptionUploadService;
import com.medicare.service.UserService;

@Controller
public class UserDashboardController {
	
	@Autowired private UserRepository userRepository;
	@Autowired private OrderRepository orderRepository;
	@Autowired private PrescriptionUploadRepository prescriptionUploadRepository;
    @Autowired private UserService userService;
    @Autowired private PasswordEncoder passwordEncoder;

	
	@GetMapping("/user/dashboard")
	@PreAuthorize("hasAuthority('ROLE_USER')")
	public String userDashboard(Model model, Principal principal) {

	    User user = userRepository.findByEmail(principal.getName()).orElseThrow();

	    if (user.getDashboardAlert() != null) {
	        model.addAttribute("statusMessage", user.getDashboardAlert());
	        user.setDashboardAlert(null);
	        userService.save(user); // Clear message after showing
	    }
	    
	    model.addAttribute("user", user);
	    return "user/dashboard";
	}
 
	@GetMapping("/user/prescriptions")
	@PreAuthorize("hasAuthority('ROLE_USER')")
	public String viewMyPrescriptions(Model model, Principal principal) {
	    User user = userRepository.findByEmail(principal.getName()).orElseThrow();
	    model.addAttribute("prescriptions", prescriptionUploadRepository.findByUser(user));
	    return "user/prescriptions";
	}

	@GetMapping("/user/profile")
	@PreAuthorize("hasAuthority('ROLE_USER')")
	public String userProfile(Model model, Principal principal) {
	    User user = userRepository.findByEmail(principal.getName()).orElseThrow();
	    model.addAttribute("user", user);
	    return "user/profile";
	}
	@PostMapping("/user/profile/update")
	@PreAuthorize("hasAuthority('ROLE_USER')")
	public String updateProfile(@ModelAttribute("user") User updatedUser, Principal principal, RedirectAttributes redirectAttributes) {
	    User user = userRepository.findByEmail(principal.getName()).orElseThrow();
	    user.setName(updatedUser.getName());
	    user.setPhone(updatedUser.getPhone());

	    userRepository.save(user);

	    redirectAttributes.addFlashAttribute("statusMessage", "Profile updated successfully!");
	    return "redirect:/user/profile";
	}

	@PostMapping("/user/update-password")
	@PreAuthorize("hasAuthority('ROLE_USER')")
	public String updatePassword(@RequestParam String currentPassword,
	                             @RequestParam String newPassword,
	                             @RequestParam String confirmNewPassword,
	                             Principal principal,
	                             RedirectAttributes redirectAttributes) {
	    
	    User user = userRepository.findByEmail(principal.getName()).orElseThrow();

	    if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
	        redirectAttributes.addFlashAttribute("error", "Current password is incorrect.");
	        return "redirect:/user/profile";
	    }

	    if (!newPassword.equals(confirmNewPassword)) {
	        redirectAttributes.addFlashAttribute("error", "New passwords do not match.");
	        return "redirect:/user/profile";
	    }

	    user.setPassword(passwordEncoder.encode(newPassword));
	    userService.save(user);

	    redirectAttributes.addFlashAttribute("success", "Password updated successfully.");
	    return "redirect:/user/profile";
	}


}
