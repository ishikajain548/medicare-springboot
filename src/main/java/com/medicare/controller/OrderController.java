package com.medicare.controller;

import java.io.ByteArrayInputStream;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.medicare.entity.Order;
import com.medicare.entity.User;
import com.medicare.repository.UserRepository;
import com.medicare.service.InvoiceService;
import com.medicare.service.OrderService;


@Controller
@RequestMapping("/orders")
public class OrderController {


    @Autowired private OrderService orderService;
    @Autowired private UserRepository userRepository;
    @Autowired private InvoiceService invoiceService;
	


	 // 🧾 Show "My Orders"
	    @GetMapping("/my")
	    @PreAuthorize("isAuthenticated()")
	    public String viewMyOrders(Principal principal, Model model) {
	        String email = principal.getName();
	        User user = userRepository.findByEmail(email).orElseThrow();
	        model.addAttribute("orders", orderService.getOrdersByUser(user));
	        return "my-orders";
	    }

	    @GetMapping("/download/{orderId}")
	    @PreAuthorize("isAuthenticated()")
	    public ResponseEntity<InputStreamResource> downloadInvoice(@PathVariable Long orderId, Principal principal) {
	        String email = principal.getName();
	        User user = userRepository.findByEmail(email).orElseThrow();
	        Order order = orderService.getOrderByIdAndUser(orderId, user);

	        ByteArrayInputStream bis = invoiceService.generateInvoice(order);

	        HttpHeaders headers = new HttpHeaders();
	        headers.add("Content-Disposition", "inline; filename=invoice_" + orderId + ".pdf");

	        return ResponseEntity
	                .ok()
	                .headers(headers)
	                .contentType(MediaType.APPLICATION_PDF)
	                .body(new InputStreamResource(bis));
	    }

}
