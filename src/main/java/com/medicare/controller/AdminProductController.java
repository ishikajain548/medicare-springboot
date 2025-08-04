package com.medicare.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.Product;
import com.medicare.service.ProductService;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

   @Autowired private  ProductService productService;
   

   @PostMapping("/admin/products/save")
   public String saveProduct(@ModelAttribute Product product,
                             @RequestParam("imageFile") MultipartFile imageFile,
                             RedirectAttributes redirectAttributes) {
       try {
           // Save image if provided
           if (!imageFile.isEmpty()) {
               String fileName = imageFile.getOriginalFilename(); // NO UUID
               Path uploadPath = Paths.get("uploads/images");

               if (!Files.exists(uploadPath)) {
                   Files.createDirectories(uploadPath);
               }

               Path filePath = uploadPath.resolve(fileName);
               Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

               product.setImage(fileName); // set image filename in DB
           }

           productService.saveProduct(product);
           redirectAttributes.addFlashAttribute("message", "Product added successfully!");
       } catch (IOException e) {
           redirectAttributes.addFlashAttribute("error", "Failed to upload image.");
           e.printStackTrace();
       }

       return "redirect:/admin/products";
   }
   @PostMapping("/admin/products/update")
   public String updateProduct(@ModelAttribute Product product,
                               @RequestParam("imageFile") MultipartFile imageFile,
                               RedirectAttributes redirectAttributes) {
       try {
           productService.updateProduct(product, imageFile);
           redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
       } catch (Exception e) {
           e.printStackTrace();
           redirectAttributes.addFlashAttribute("error", "Something went wrong while updating the product.");
       }

       return "redirect:/admin/products";
   }



}
