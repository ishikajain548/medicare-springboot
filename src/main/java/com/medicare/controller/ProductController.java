package com.medicare.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.medicare.entity.Product;
import com.medicare.repository.ProductRepository;

@Controller
public class ProductController {
	
	@Autowired private ProductRepository productRepository;

	
	  @GetMapping("/products")
	    public String productsByCategory(@RequestParam(required = false) String category, Model model) {
	        List<Product> products;

	        if (category != null && !category.isEmpty()) {
	            products = productRepository.findByCategoryName(category);
	            model.addAttribute("categoryName", category);
	        } else {
	            products = productRepository.findAll();
	            model.addAttribute("categoryName", "All Products");
	        }

	        model.addAttribute("allProducts", products);
	        return "products"; // this is your new page to show category-wise products
	    }
	  @GetMapping("/product/{id}")
	  public String viewProductDetail(@PathVariable Long id, Model model) {
	      Product product = productRepository.getProductById(id);
	      model.addAttribute("product", product);
	      return "product-detail"; 
	  }
	  @GetMapping("/search")
	  public String searchProducts(@RequestParam("keyword") String query, Model model) {
	      List<Product> results = productRepository.searchByName(query);
	      model.addAttribute("allProducts", results); // also fix attribute name
	      model.addAttribute("categoryName", "Search Results for: " + query);
	      return "products"; // reuse your category-wise view
	  }

	
	  
	  
}
