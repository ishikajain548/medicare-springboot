package com.medicare.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.CartItem;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.ProductRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.CartService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

	    @Autowired
	    private ProductRepository productRepository;

	    @Autowired
	    private CartService cartService;

	    @Autowired
	    private UserRepository userRepository;
	    
	    @Autowired
	    private HttpServletRequest request;

	    @GetMapping("/add/{productId}") // Use GetMapping if using link
	    @PreAuthorize("isAuthenticated()")
	    public String addToCart(@PathVariable Long productId, Principal principal, RedirectAttributes redirectAttributes,HttpSession session) {
	        
	        if (principal == null) {
	            redirectAttributes.addFlashAttribute("message", "Please login to add items to cart.");
	            return "redirect:/login";
	        }
	        
	        String email = principal.getName();
	        User user = userRepository.findByEmail(email).orElseThrow();
	        Product product = productRepository.findById(productId).orElseThrow();

	        cartService.addToCart(user, product);
	        redirectAttributes.addFlashAttribute("message", product.getName() + " added to cart!");
	        
	        // Redirect to cart after adding item
	        List<CartItem> updatedCart = cartService.getUserCart(user);
	        session.setAttribute("cartCount", updatedCart.size());

	        return "redirect:/cart";
	    }

	    @GetMapping("/increase/{itemId}")
	    @PreAuthorize("isAuthenticated()")
	    public String increaseQuantity(@PathVariable Long itemId, Principal principal, RedirectAttributes redirectAttributes) {
	        boolean increased = cartService.increaseQuantity(itemId, principal.getName());

	        if (!increased) {
	            redirectAttributes.addFlashAttribute("error", "Cannot increase quantity. Product stock limit reached.");
	        }

	        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
	        List<CartItem> updatedCart = cartService.getUserCart(user);
	        request.getSession().setAttribute("cartCount", updatedCart.size());

	        return "redirect:/cart";
	    }


	    @GetMapping("/decrease/{itemId}")
	    @PreAuthorize("isAuthenticated()")
	    public String decreaseQuantity(@PathVariable Long itemId, Principal principal) {
	        cartService.decreaseQuantity(itemId, principal.getName());

	        // Update session cart count
	        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
	        List<CartItem> updatedCart = cartService.getUserCart(user);
	        request.getSession().setAttribute("cartCount", updatedCart.size());

	        return "redirect:/cart";
	    }
	    
	    @PostMapping("/remove/{itemId}")
	    @PreAuthorize("isAuthenticated()")
	    public String removeFromCart(@PathVariable Long itemId, Principal principal, HttpServletRequest request,RedirectAttributes redirectAttributes) {
	        String email = principal.getName();
	        cartService.removeItem(itemId, email);  // service method call

	        // Update cart count in session
	        User user = userRepository.findByEmail(email).orElseThrow();
	        List<CartItem> updatedCart = cartService.getUserCart(user);
	        request.getSession().setAttribute("cartCount", updatedCart.size());
	        redirectAttributes.addFlashAttribute("message", "Item removed from cart!");

	        return "redirect:/cart";
	    }


	    @GetMapping
	    @PreAuthorize("isAuthenticated()")
	    public String viewCart(Model model, Principal principal,HttpSession session) {
	        String email = principal.getName();
	        User user = userRepository.findByEmail(email).orElseThrow();
	        List<CartItem> cartItems = cartService.getUserCart(user);
	        double total = cartItems.stream()
	                        .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
	                        .sum();

	     // Set cart item count in session
	        session.setAttribute("cartCount", cartItems.size());

	        model.addAttribute("cartItems", cartItems);
	        model.addAttribute("total", total);
	        return "cart";
	    }
	}


