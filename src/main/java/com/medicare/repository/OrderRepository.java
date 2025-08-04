package com.medicare.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medicare.entity.Order;
import com.medicare.entity.User;

public interface OrderRepository extends JpaRepository<Order, Long>{
    List<Order> findByUser(User user);

	Order findByIdAndUser(Long orderId, User user);

	Optional<Order> findTopByUserOrderByOrderDateDesc(User user);

    List<Order> findAllByOrderByOrderDateDesc();

	long countByUser(User user);

	

}
