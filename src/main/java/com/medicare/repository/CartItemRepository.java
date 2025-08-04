package com.medicare.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medicare.entity.CartItem;
import com.medicare.entity.Product;
import com.medicare.entity.User;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);
	void deleteAllByUser(User user);
	void deleteByUserAndProduct(User user, Product product);
	void removeByUserAndProduct(User user, Product product);


}
