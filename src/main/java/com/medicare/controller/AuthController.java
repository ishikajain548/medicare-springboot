package com.medicare.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.medicare.entity.CartItem;
import com.medicare.entity.Category;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.CategoryRepository;
import com.medicare.repository.ProductRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.CartService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController 
{
    @Autowired
    private  CategoryRepository categoryRepository;
	@Autowired
    private UserRepository userRepo;
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private CartService cartService;
	
    
	@Autowired
	private PasswordEncoder passwordEncoder;


    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user",new User());
    	return "register";
    }
    
    @PostMapping("/register")
    public String register(@ModelAttribute User user,Model model) {
       
    	if (!user.getPassword().equals(user.getConfirmPassword())) {
            model.addAttribute("message", "Password & Confirm Password do not match!");
            return "register";
        }
    	
    	user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        userRepo.save(user);
        return "redirect:/login";
    }
    

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

   
 
    @GetMapping("/")
    public String home(Model model,Principal principal,HttpSession session) {
    	if (principal != null) {
            String email = principal.getName();
            User user = userRepo.findByEmail(email).orElse(null);

            if (user != null) {
                List<CartItem> cartItems = cartService.getUserCart(user);
                session.setAttribute("cartCount", cartItems.size());
            }
        }
        List<Category> categories = categoryRepository.findAll();
        List<Product> allProducts = productRepository.findAll();

        model.addAttribute("categories", categories);
        model.addAttribute("allProducts", allProducts);

        return "home"; // loads home.html
    }

}
