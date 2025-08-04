package com.medicare.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.OrderService;
import com.medicare.service.PrescriptionUploadService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/prescription")
public class PrescriptionUploadController {

    public static final String PRESCRIPTION_UPLOAD_DIR = "uploads/prescriptions/";

    @Autowired
    private PrescriptionUploadService prescriptionUploadService;

   @Autowired OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired CartItemRepository cartItemRepository;
    
    // Show upload form
    @GetMapping("/upload")
	@PreAuthorize("isAuthenticated()")
    public String showUploadForm(HttpSession session, Model model) {
        List<Product> productsRequiringPrescription = (List<Product>) session.getAttribute("prescriptionProducts");
        if (productsRequiringPrescription == null || productsRequiringPrescription.isEmpty()) {
            return "redirect:/order/success"; // no need to upload
        }
        model.addAttribute("products", productsRequiringPrescription);
        return "prescription/upload";
    }

 
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public String uploadPrescription(@RequestParam("file") MultipartFile file,
                                     HttpSession session,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(principal.getName()).orElseThrow();

        List<Product> prescriptionProducts = (List<Product>) session.getAttribute("prescriptionProducts");
        if (prescriptionProducts == null || prescriptionProducts.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "No prescription-required products found.");
            return "redirect:/cart";
        }

        // 🟡 Get checkout data from session
        String fullName = (String) session.getAttribute("checkout_fullName");
        String address = (String) session.getAttribute("checkout_address");
        String phone = (String) session.getAttribute("checkout_phone");

        if (fullName == null || address == null || phone == null) {
            redirectAttributes.addFlashAttribute("error", "Missing checkout information. Please fill checkout form first.");
            return "redirect:/checkout";
        }

        // Save file without UUID
        String fileName = file.getOriginalFilename();
        Path uploadPath = Paths.get("uploads/prescriptions");
        try {
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to upload prescription.");
            return "redirect:/prescription/upload";
        }

        // ✅ Save prescription entries with checkout details
        prescriptionUploadService.savePrescription(
            "/uploads/prescriptions/" + fileName,
            user,
            prescriptionProducts,
            fullName,
            address,
            phone
        );

        redirectAttributes.addFlashAttribute("message", "Prescription uploaded successfully. Your order will be placed after admin approval.");
        return "redirect:/prescription/prescription_pending";
    }


    @GetMapping("/prescription_pending")
    @PreAuthorize("isAuthenticated()")
    public String showPendingMessagePage() {
        return "prescription_pending"; // No folder prefix
    }



    
}