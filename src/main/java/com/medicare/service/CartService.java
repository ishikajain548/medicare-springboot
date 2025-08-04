package com.medicare.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.CartItem;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.UserRepository;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private UserRepository userRepository;

    public void addToCart(User user, Product product) {
        Optional<CartItem> existingItem = cartItemRepository.findByUserAndProduct(user, product);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(1);
            cartItemRepository.save(item);
        }
    }

    public List<CartItem> getUserCart(User user) {
        return cartItemRepository.findByUser(user);
    }
    public boolean increaseQuantity(Long itemId, String email) {
        CartItem item = cartItemRepository.findById(itemId).orElseThrow();
        if (item.getUser().getEmail().equals(email)) {
            int currentQty = item.getQuantity();
            int availableStock = item.getProduct().getQuantity(); // from product table

            if (currentQty < availableStock) {
                item.setQuantity(currentQty + 1);
                cartItemRepository.save(item);
                return true;
            }
        }
        return false;
    }



    public void decreaseQuantity(Long itemId, String email) {
        CartItem item = cartItemRepository.findById(itemId).orElseThrow();
        if (item.getUser().getEmail().equals(email) && item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cartItemRepository.save(item);
        }
    }
    
    public void removeItem(Long itemId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        CartItem item = cartItemRepository.findById(itemId)
                        .orElseThrow(() -> new RuntimeException("Item not found"));

        // Make sure the item belongs to this user
        if (item.getUser().getId().equals(user.getId())) {
            cartItemRepository.delete(item);
        } else {
            throw new RuntimeException("Unauthorized access");
        }
    }
    
    public void clearUserCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);
    }

    public void removeByUserAndProduct(User user, Product product) {
        cartItemRepository.findByUserAndProduct(user, product)
            .ifPresent(cartItemRepository::delete);
    }



}

