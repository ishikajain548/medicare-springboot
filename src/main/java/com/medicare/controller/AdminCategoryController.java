package com.medicare.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.Category;
import com.medicare.service.CategoryService;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/categories")
public class AdminCategoryController {

	 @Autowired
	    private CategoryService categoryService;

	    @GetMapping
	    public String viewCategories(Model model) {
	        model.addAttribute("categories", categoryService.getAllCategories());
	        return "admin/manage_categories";
	    }
	    
	    @PostMapping("/add")
	    public String addCategory(@RequestParam String name,
	                              @RequestParam("imageFile") MultipartFile imageFile,
	                              Model model) {
	        try {
	            if (!imageFile.isEmpty()) {
	                String fileName = imageFile.getOriginalFilename();  // ← No UUID, original filename
	                Path uploadPath = Paths.get("uploads/images");
	                Files.createDirectories(uploadPath);
	                Path filePath = uploadPath.resolve(fileName);
	                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

	                boolean added = categoryService.addCategory(name, fileName);
	                model.addAttribute(added ? "message" : "error", added ? "Category added!" : "Category already exists!");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	            model.addAttribute("error", "Failed to add category.");
	        }

	        model.addAttribute("categories", categoryService.getAllCategories());
	        return "admin/manage_categories";
	    }

	    @GetMapping("/delete/{id}")
	    public String deleteCategory(@PathVariable Long id, Model model) {
	        categoryService.deleteCategory(id);
	        model.addAttribute("message", "Category deleted successfully!");
	        model.addAttribute("categories", categoryService.getAllCategories());
	        return "admin/manage_categories";
	    }
	    
	    @GetMapping("/edit/{id}")
	    public String editCategoryForm(@PathVariable Long id, Model model) {
	        Category category = categoryService.getCategoryById(id);
	        model.addAttribute("category", category);
	        return "admin/edit_categories";
	    }

	    @PostMapping("/update")
	    public String updateCategory(@RequestParam Long id,
	                                 @RequestParam String name,
	                                 @RequestParam("imageFile") MultipartFile imageFile,
	                                 RedirectAttributes redirectAttributes) {
	        try {
	            Category category = categoryService.getCategoryById(id);
	            category.setName(name);

	            if (!imageFile.isEmpty()) {
	                String fileName = imageFile.getOriginalFilename();
	                Path uploadPath = Paths.get("uploads/images");
	                Files.createDirectories(uploadPath);
	                Path filePath = uploadPath.resolve(fileName);
	                Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
	                category.setImage(fileName);
	            }

	            categoryService.saveCategory(category);
	            redirectAttributes.addFlashAttribute("message", "Category updated successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	            redirectAttributes.addFlashAttribute("error", "Failed to update category.");
	        }

	        return "redirect:/admin/categories";
	    }

}
