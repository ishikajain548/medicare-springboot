package com.medicare.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.CartItem;
import com.medicare.entity.Order;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.ProductRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.CartService;
import com.medicare.service.OrderService;

import jakarta.servlet.http.HttpSession;

@Controller
public class CheckoutController {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private CartService cartService;
	
	@Autowired
	private OrderService orderService;
	
	@Autowired CartItemRepository cartItemRepository;
	
	
	@Autowired ProductRepository productRepository;
	
	
	@GetMapping("/checkout")
	@PreAuthorize("isAuthenticated()")
	public String checkoutPage(Model model, Principal principal) {
	    String email = principal.getName();
	    User user = userRepository.findByEmail(email).orElseThrow();
	    List<CartItem> cartItems = cartService.getUserCart(user);
	    double total = cartItems.stream()
	                            .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
	                            .sum();

	    model.addAttribute("cartItems", cartItems);
	    model.addAttribute("total", total);
	    return "checkout";
	}

	@PostMapping("/checkout/place-order")
	@PreAuthorize("isAuthenticated()")
	public String placeOrderCheck(@RequestParam String fullName,
	                              @RequestParam String address,
	                              @RequestParam String phone,
	                              Principal principal,
	                              RedirectAttributes redirectAttributes,
	                              HttpSession session) {

	    // Step 1: Get the logged-in user
	    String email = principal.getName();
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // Step 2: Fetch user's cart items
	    List<CartItem> cartItems = cartItemRepository.findByUser(user);

	    if (cartItems.isEmpty()) {
	        redirectAttributes.addFlashAttribute("error", "Your cart is empty.");
	        return "redirect:/cart";
	    }

	    // Step 3: Check if any product requires a prescription
	    boolean prescriptionRequired = cartItems.stream()
	            .anyMatch(item -> item.getProduct().isPrescriptionRequired());

	    System.out.println("Prescription required? " + prescriptionRequired);

	    
	    // Step 4: Save checkout details in session for later use
        session.setAttribute("checkout_pending", true);  // flag to block auto-order

	    session.setAttribute("checkout_fullName", fullName);
	    session.setAttribute("checkout_address", address);
	    session.setAttribute("checkout_phone", phone);
	    session.setAttribute("checkout_cartItems", cartItems); // helpful if we need them later

	    
	    if (prescriptionRequired) {
	        List<Product> prescriptionProducts = cartItems.stream()
	            .map(CartItem::getProduct)
	            .filter(Product::isPrescriptionRequired)
	            .collect(Collectors.toList());
	        session.setAttribute("prescriptionProducts", prescriptionProducts);
	        return "redirect:/prescription/upload";
	    }

	    if (!prescriptionRequired) {
	        // Just validate stock
	        for (CartItem item : cartItems) {
	            Product product = item.getProduct();
	            int currentStock = product.getQuantity();
	            int orderedQty = item.getQuantity();

	            if (orderedQty > currentStock) {
	                redirectAttributes.addFlashAttribute("error", "Not enough stock for " + product.getName());
	                return "redirect:/cart";
	            }
	        }
	    }

	    // Step 5: No prescription needed → place order directly
	  List<Product> orderedProducts= orderService.placeOrderAndReturnProducts(user, fullName, address, phone);

	    // Clear cart and session
	    cartItemRepository.deleteAll(cartItems); // optional if you want to clear DB-side cart
	    session.removeAttribute("cartItems");     // clear cart from session if you store it there

	    redirectAttributes.addFlashAttribute("message", "Order placed successfully!");
	    return "redirect:/order/success";
 	}




	
	

	@GetMapping("/order/success")
	@PreAuthorize("isAuthenticated()")
	public String orderSuccess(Principal principal, Model model) {
	    String email = principal.getName();
	    User user = userRepository.findByEmail(email).orElseThrow();

	    // Get the most recent order
	    Order latestOrder = orderService.getLatestOrderByUser(user);

	    if (latestOrder == null) {
	        return "redirect:/"; // fallback in case no order found
	    }

	    model.addAttribute("order", latestOrder); // Send only the latest order
	    return "order-success";
	}


}
