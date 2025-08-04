package com.medicare.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;


@Entity
@Table(name="orders")
public class Order {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @ManyToOne
 private User user;

 private LocalDateTime orderDate;

 private double totalAmount;

 private String status;
 
 // ✅ Add these fields:
 private String fullName;

 private String address;

 private String phone;
 
 @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,orphanRemoval = true)
 private List<OrderItem> items = new ArrayList<>();

 public Long getId() {
	return id;
 }

 public void setId(Long id) {
	this.id = id;
 }

 public User getUser() {
	return user;
 }

 public void setUser(User user) {
	this.user = user;
 }

 public LocalDateTime getOrderDate() {
	return orderDate;
 }

 public void setOrderDate(LocalDateTime orderDate) {
	this.orderDate = orderDate;
 }

 public double getTotalAmount() {
	return totalAmount;
 }

 public void setTotalAmount(double totalAmount) {
	this.totalAmount = totalAmount;
 }

 public List<OrderItem> getItems() {
	return items;
 }

 public void setItems(List<OrderItem> items) {
	this.items = items;
 }

 public String getStatus() {
	return status;
 }

 public void setStatus(String status) {
	this.status = status;
 }

 public String getFullName() {
	return fullName;
 }

 public void setFullName(String fullName) {
	this.fullName = fullName;
 }

 public String getAddress() {
	return address;
 }

 public void setAddress(String address) {
	this.address = address;
 }

 public String getPhone() {
	return phone;
 }

 public void setPhone(String phone) {
	this.phone = phone;
 }


 
 
}
