package com.medicare.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.CartItem;
import com.medicare.entity.Order;
import com.medicare.entity.OrderItem;
import com.medicare.entity.PrescriptionUpload;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.OrderRepository;
import com.medicare.repository.PrescriptionUploadRepository;
import com.medicare.repository.ProductRepository;

@Service
public class OrderService {
    
	@Autowired
	public CartService cartService;
	
    @Autowired 
    private OrderRepository orderRepo;
    
    @Autowired private PrescriptionUploadRepository prescriptionUploadRepository;

    @Autowired private ProductRepository productRepo;
	
//    public List<Product> placeOrderAndReturnProducts(User user, String fullName, String address, String phone) {
//
//        List<CartItem> cartItems = cartService.getUserCart(user);
//
//        if (cartItems.isEmpty()) {
//            return null;
//        }
//
//        Order order = new Order();
//        order.setUser(user);
//        order.setOrderDate(LocalDateTime.now());
//        order.setStatus("Placed");
//        order.setFullName(fullName);
//        order.setAddress(address);
//        order.setPhone(phone);
//
//        List<OrderItem> orderItems = new ArrayList<>();
//        List<Product> orderedProducts = new ArrayList<>();
//        double total = 0;
//
//        for (CartItem cartItem : cartItems) {
//        	
//        	   Product product = cartItem.getProduct();
//
//               // Reduce stock based on ordered quantity
//               int orderedQty = cartItem.getQuantity();
//               if (product.getQuantity() < orderedQty) {
//                   throw new IllegalArgumentException("Product " + product.getName() + " is out of stock or has insufficient quantity.");
//               }
//               product.setQuantity(product.getQuantity() - orderedQty);
//
//        	
//            OrderItem item = new OrderItem();
//            item.setOrder(order);
//            item.setProduct(cartItem.getProduct());
//            item.setQuantity(cartItem.getQuantity());
//            item.setPrice(cartItem.getProduct().getPrice());
//
//            orderItems.add(item);
//            orderedProducts.add(cartItem.getProduct());
//            total += item.getQuantity() * item.getPrice();
//        }
//
//        order.setItems(orderItems);
//        order.setTotalAmount(total);
//
//        orderRepo.save(order);
//        productRepo.saveAll(orderedProducts); // Save updated stock
//        cartService.clearUserCart(user);
//
//        return orderedProducts;
//    }
//  
//    
//    public List<Product> placeOrderAndReturnProducts(User user, String fullName, String address, String phone) {
//        List<CartItem> cartItems = cartService.getUserCart(user);
//
//        if (cartItems.isEmpty()) return null;
//
//        Order order = new Order();
//        order.setUser(user);
//        order.setOrderDate(LocalDateTime.now());
//        order.setStatus("Placed");
//        order.setFullName(fullName);
//        order.setAddress(address);
//        order.setPhone(phone);
//
//        List<OrderItem> orderItems = new ArrayList<>();
//        Set<Product> modifiedProducts = new HashSet<>();
//        double total = 0;
//
//        for (CartItem cartItem : cartItems) {
//            Product product = cartItem.getProduct();
//            int orderedQty = cartItem.getQuantity();
//
//            if (product.getQuantity() < orderedQty) {
//                throw new IllegalArgumentException("Product " + product.getName() + " is out of stock or has insufficient quantity.");
//            }
//
//            product.setQuantity(product.getQuantity() - orderedQty);
//            modifiedProducts.add(product);
//
//            OrderItem item = new OrderItem();
//            item.setOrder(order);
//            item.setProduct(product);
//            item.setQuantity(orderedQty);
//            item.setPrice(product.getPrice());
//
//            orderItems.add(item);
//            total += orderedQty * product.getPrice();
//        }
//
//        order.setItems(orderItems);
//        order.setTotalAmount(total);
//
//        orderRepo.save(order);
//        productRepo.saveAll(modifiedProducts); // Save only changed products
//        cartService.clearUserCart(user);
//
//        return new ArrayList<>(modifiedProducts);
//    }

    
    public List<Product> placeOrderAndReturnProducts(User user, String fullName, String address, String phone) {
        List<CartItem> cartItems = cartService.getUserCart(user);
        if (cartItems.isEmpty()) return null;

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Placed");
        order.setFullName(fullName);
        order.setAddress(address);
        order.setPhone(phone);

        List<OrderItem> orderItems = new ArrayList<>();
        Set<Product> updatedProducts = new HashSet<>();
        double total = 0;

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int qty = cartItem.getQuantity();

            if (product.getQuantity() < qty) {
                throw new IllegalArgumentException("Insufficient stock for: " + product.getName());
            }

            // Reduce stock once
            product.setQuantity(product.getQuantity() - qty);
            updatedProducts.add(product); // track modified product

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(qty);
            item.setPrice(product.getPrice());

            orderItems.add(item);
            total += qty * product.getPrice();
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);
        orderRepo.save(order);
        cartService.clearUserCart(user);

        return new ArrayList<>(updatedProducts);
    }

    
    public List<Product> placePrescriptionOrderAndReturnProducts(User user, String fullName, String address, String phone) {
        // 1. Get all approved prescriptions of this user
        List<PrescriptionUpload> approvedPrescriptions = prescriptionUploadRepository.findByUserAndStatus(user, "Approved");

        if (approvedPrescriptions.isEmpty()) {
            return null; // No approved prescriptions
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Placed");
        order.setFullName(fullName);
        order.setAddress(address);
        order.setPhone(phone);

        List<OrderItem> orderItems = new ArrayList<>();
        List<Product> orderedProducts = new ArrayList<>();
        double total = 0;

        for (PrescriptionUpload prescription : approvedPrescriptions) {
            Product product = prescription.getProduct();
           

            // Reduce stock (1 item per prescription)
            if (product.getQuantity() < 1) {
                throw new IllegalArgumentException("Product " + product.getName() + " is out of stock.");
            }
            product.setQuantity(product.getQuantity() - 1);


            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(1); // By default 1 per prescription
            item.setPrice(product.getPrice());

            orderItems.add(item);
            orderedProducts.add(product);
            total += product.getPrice();

            // Optional: Change status to "Ordered"
            prescription.setStatus("Ordered");
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);

        orderRepo.save(order);
        prescriptionUploadRepository.saveAll(approvedPrescriptions); // Save status changes
        productRepo.saveAll(orderedProducts); // Save updated stock
        return orderedProducts;
    }



	
	 public List<Order> getOrdersByUser(User user) {
	        return orderRepo.findByUser(user);
	    }

	 public Order getOrderByIdAndUser(Long orderId, User user) {
		return orderRepo.findByIdAndUser(orderId,user);
	 }

	 public Order getLatestOrderByUser(User user) {
		    return orderRepo.findTopByUserOrderByOrderDateDesc(user).orElse(null);

	 }
	 public List<Order> getAllOrders() {
	        return orderRepo.findAllByOrderByOrderDateDesc();
	    }

	    public Order getOrderById(Long id) {
	        return orderRepo.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
	    }
	    
	   

}
