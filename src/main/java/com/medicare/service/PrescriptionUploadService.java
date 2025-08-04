package com.medicare.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.CartItem;
import com.medicare.entity.Order;
import com.medicare.entity.OrderItem;
import com.medicare.entity.PrescriptionUpload;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.OrderRepository;
import com.medicare.repository.PrescriptionUploadRepository;
import com.medicare.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
public class PrescriptionUploadService {

    @Autowired private OrderRepository orderRepository;

    @Autowired private ProductRepository productRepo;
    @Autowired
    private PrescriptionUploadRepository prescriptionUploadRepository;

    @Autowired private CartItemRepository cartItemRepository;
    
    @Autowired private CartService cartService;
    

  
    public void savePrescription(String filePath, User user, List<Product> products,
            String fullName, String address, String phone) {
for (Product product : products) {
PrescriptionUpload upload = new PrescriptionUpload();
upload.setUser(user);
upload.setProduct(product);
upload.setFilePath(filePath);
upload.setUploadedAt(LocalDateTime.now());
upload.setStatus("Pending");

//  Store checkout info temporarily
upload.setFullName(fullName);
upload.setAddress(address);
upload.setPhone(phone);

prescriptionUploadRepository.save(upload);
}
}

    
    // Update prescription status
    public void updateStatus(Long id, String newStatus) {
        PrescriptionUpload prescription = prescriptionUploadRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Prescription not found"));
        prescription.setStatus(newStatus);
        prescriptionUploadRepository.save(prescription);
    }

    // Find pending prescription by user (optional use case)
    public Optional<PrescriptionUpload> findPendingByUser(User user) {
        return prescriptionUploadRepository.findTopByUserAndStatus(user, "Pending");
    }

    // Get all prescriptions (for admin view)
    public List<PrescriptionUpload> getAllPrescriptions() {
        return prescriptionUploadRepository.findAll();
    }


//
//    
//    @Transactional
//    public void approvePrescriptionAndCreateOrder(Long prescriptionId) {
//        PrescriptionUpload prescription = prescriptionUploadRepository.findById(prescriptionId)
//                .orElseThrow(() -> new RuntimeException("Prescription not found"));
//
//        // 1. Mark prescription as Approved
//        prescription.setStatus("Approved");
//        prescriptionUploadRepository.save(prescription);
//
//        User user = prescription.getUser();
//
//        // 2. Get all cart items
//        List<CartItem> cartItems = cartItemRepository.findByUser(user);
//        if (cartItems.isEmpty()) return;
//
//        // 3. Get all approved prescriptions of that uploadedAt time
//        List<PrescriptionUpload> approvedPrescriptions = prescriptionUploadRepository
//                .findByUserAndUploadedAt(user, prescription.getUploadedAt())
//                .stream()
//                .filter(p -> "Approved".equals(p.getStatus()))
//                .toList();
//
//        if (approvedPrescriptions.isEmpty()) return;
//
//        // 4. Create order
//        Order order = new Order();
//        order.setUser(user);
//        order.setFullName(prescription.getFullName());
//        order.setPhone(prescription.getPhone());
//        order.setAddress(prescription.getAddress());
//        order.setOrderDate(LocalDateTime.now());
//        order.setStatus("Approved");
//
//        List<OrderItem> orderItems = new ArrayList<>();
//        double totalAmount = 0.0;
//
//        for (CartItem cartItem : cartItems) {
//            Product product = cartItem.getProduct();
//            int quantity = cartItem.getQuantity();
//
//            // If product requires prescription, check if it’s approved
//            if (product.isPrescriptionRequired()) {
//                boolean isApproved = approvedPrescriptions.stream()
//                        .anyMatch(p -> p.getProduct().getId().equals(product.getId()));
//                if (!isApproved) continue; // skip unapproved prescription-required items
//            }
//
//            OrderItem item = new OrderItem();
//            item.setProduct(product);
//            item.setQuantity(quantity);
//            item.setPrice(product.getPrice());
//            item.setOrder(order);
//
//            orderItems.add(item);
//            totalAmount += item.getPrice() * quantity;
//        }
//
//        if (orderItems.isEmpty()) return;
//
//        order.setItems(orderItems);
//        order.setTotalAmount(totalAmount);
//        orderRepository.save(order);
//
//        // 5. Remove only ordered items from cart
//        for (OrderItem item : orderItems) {
//            cartItemRepository.deleteByUserAndProduct(user, item.getProduct());
//        }
//    }

//    
//    @Transactional
//    public void approvePrescriptionAndCreateOrder(Long prescriptionId) {
//        PrescriptionUpload prescription = prescriptionUploadRepository.findById(prescriptionId)
//                .orElseThrow(() -> new RuntimeException("Prescription not found"));
//
//        // 1. Mark prescription as Approved
//        prescription.setStatus("Approved");
//        prescriptionUploadRepository.save(prescription);
//
//        User user = prescription.getUser();
//
//        // 2. Get all cart items
//        List<CartItem> cartItems = cartItemRepository.findByUser(user);
//        if (cartItems.isEmpty()) return;
//
//        // 3. Get all approved prescriptions at same upload time
//        List<PrescriptionUpload> approvedPrescriptions = prescriptionUploadRepository
//                .findByUserAndUploadedAt(user, prescription.getUploadedAt())
//                .stream()
//                .filter(p -> "Approved".equals(p.getStatus()))
//                .toList();
//
//        if (approvedPrescriptions.isEmpty()) return;
//
//        Order order = new Order();
//        order.setUser(user);
//        order.setFullName(prescription.getFullName());
//        order.setPhone(prescription.getPhone());
//        order.setAddress(prescription.getAddress());
//        order.setOrderDate(LocalDateTime.now());
//        order.setStatus("Approved");
//
//        List<OrderItem> orderItems = new ArrayList<>();
//        Set<Product> modifiedProducts = new HashSet<>();
//        double totalAmount = 0.0;
//
//        for (CartItem cartItem : cartItems) {
//            Product product = cartItem.getProduct();
//            int quantity = cartItem.getQuantity();
//
//            // If prescription required → check if approved
//            if (product.isPrescriptionRequired()) {
//                boolean isApproved = approvedPrescriptions.stream()
//                        .anyMatch(p -> p.getProduct().getId().equals(product.getId()));
//                if (!isApproved) continue;
//            }
//
//            // Check stock
//            if (product.getQuantity() < quantity) continue;
//
//            // Reduce stock
//            product.setQuantity(product.getQuantity() - quantity);
//            modifiedProducts.add(product);
//
//            OrderItem item = new OrderItem();
//            item.setProduct(product);
//            item.setQuantity(quantity);
//            item.setPrice(product.getPrice());
//            item.setOrder(order);
//
//            orderItems.add(item);
//            totalAmount += product.getPrice() * quantity;
//        }
//
//        if (orderItems.isEmpty()) return;
//
//        order.setItems(orderItems);
//        order.setTotalAmount(totalAmount);
//        orderRepository.save(order);
//        productRepo.saveAll(modifiedProducts);
//
//        // Remove only ordered items from cart
//        for (OrderItem item : orderItems) {
//            cartItemRepository.deleteByUserAndProduct(user, item.getProduct());
//        }
//    }

    @Transactional
    public void approvePrescriptionAndCreateOrder(Long prescriptionId) {
        PrescriptionUpload prescription = prescriptionUploadRepository.findById(prescriptionId)
            .orElseThrow(() -> new RuntimeException("Prescription not found"));

        prescription.setStatus("Approved");
        prescriptionUploadRepository.save(prescription);

        User user = prescription.getUser();
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) return;

        List<PrescriptionUpload> approvedPrescriptions = prescriptionUploadRepository
            .findByUserAndUploadedAt(user, prescription.getUploadedAt())
            .stream().filter(p -> "Approved".equals(p.getStatus())).toList();

        if (approvedPrescriptions.isEmpty()) return;

        Order order = new Order();
        order.setUser(user);
        order.setFullName(prescription.getFullName());
        order.setPhone(prescription.getPhone());
        order.setAddress(prescription.getAddress());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Approved");

        List<OrderItem> orderItems = new ArrayList<>();
        Set<Product> updatedProducts = new HashSet<>();
        double totalAmount = 0.0;

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            if (product.isPrescriptionRequired()) {
                boolean approved = approvedPrescriptions.stream()
                    .anyMatch(p -> p.getProduct().getId().equals(product.getId()));
                if (!approved) continue;
            }

            if (product.getQuantity() < quantity) continue;

            product.setQuantity(product.getQuantity() - quantity);
            updatedProducts.add(product);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setPrice(product.getPrice());
            item.setOrder(order);

            orderItems.add(item);
            totalAmount += quantity * product.getPrice();
        }

        if (orderItems.isEmpty()) return;

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        orderRepository.save(order);
        

        for (OrderItem item : orderItems) {
            cartItemRepository.deleteByUserAndProduct(user, item.getProduct());
        }
    }

    
    public PrescriptionUpload findById(Long id) {
        return prescriptionUploadRepository.findById(id)
               .orElseThrow(() -> new RuntimeException("Prescription not found"));
    }


}
