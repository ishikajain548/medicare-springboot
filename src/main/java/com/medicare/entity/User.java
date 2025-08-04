package com.medicare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name="users")
public class User 
{
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
   private Long id;
   
   private String name;
   
   private String email;
   
   private String password;
   
   private String role;
   
   private boolean enabled = true;

   @Transient
   private String confirmPassword;

   private String phone;

   @Column(name = "dashboard_alert")
   private String dashboardAlert;

   
   public String getDashboardAlert() {
	return dashboardAlert;
}

   public void setDashboardAlert(String dashboardAlert) {
	this.dashboardAlert = dashboardAlert;
   }

   public String getConfirmPassword() {
	return confirmPassword;
}

   public void setConfirmPassword(String confirmPassword) {
	this.confirmPassword = confirmPassword;
   }

   public String getPhone() {
	return phone;
   }

   public void setPhone(String phone) {
	this.phone = phone;
   }

   public Long getId() {
	return id;
   }

   public void setId(Long id) {
	this.id = id;
   }

   public String getName() {
	return name;
   }

   public void setName(String name) {
	this.name = name;
   }

   public String getEmail() {
	return email;
   }

   public void setEmail(String email) {
	this.email = email;
   }

   public String getPassword() {
	return password;
   }

   public void setPassword(String password) {
	this.password = password;
   }

   public String getRole() {
	return role;
   }

   public void setRole(String role) {
	this.role = role;
   }

   public boolean isEnabled() {
	return enabled;
   }

   public void setEnabled(boolean enabled) {
	this.enabled = enabled;
   }

   
}
