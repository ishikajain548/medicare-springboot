package com.medicare.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.medicare.entity.Product;
import com.medicare.repository.ProductRepository;

@Service
public class ProductService
{
  @Autowired private ProductRepository productRepository;
  
  public List<Product> getAllProducts() {
	    return productRepository.findAll();
	}

  public Page<Product> getAllProducts(int pageNo, int pageSize) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    return productRepository.findAll(pageable);
	}
  public Product getProductById(Long id) {
	    return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
	}

//  public void updateProduct(Product updatedProduct) {
//	    Product existingProduct = productRepository.findById(updatedProduct.getId())
//	        .orElseThrow(() -> new RuntimeException("Product not found"));
//
//	    // Update only relevant fields
//	    existingProduct.setName(updatedProduct.getName());
//	    existingProduct.setBrand(updatedProduct.getBrand());
//	    existingProduct.setCategory(updatedProduct.getCategory());
//	    existingProduct.setPrice(updatedProduct.getPrice());
//	    existingProduct.setQuantity(updatedProduct.getQuantity());
//	    existingProduct.setDescription(updatedProduct.getDescription());
//	    existingProduct.setDosage(updatedProduct.getDosage());
//	    existingProduct.setExpiryDate(updatedProduct.getExpiryDate());
//	    existingProduct.setPrescriptionRequired(updatedProduct.isPrescriptionRequired());
//
//	    // Image update removed
//
//	    productRepository.save(existingProduct);
//	}

  public void updateProduct(Product updatedProduct, MultipartFile imageFile) {
	    Product existingProduct = productRepository.findById(updatedProduct.getId())
	        .orElseThrow(() -> new RuntimeException("Product not found"));

	    // Update fields
	    existingProduct.setName(updatedProduct.getName());
	    existingProduct.setBrand(updatedProduct.getBrand());
	    existingProduct.setCategory(updatedProduct.getCategory());
	    existingProduct.setPrice(updatedProduct.getPrice());
	    existingProduct.setQuantity(updatedProduct.getQuantity());
	    existingProduct.setDescription(updatedProduct.getDescription());
	    existingProduct.setDosage(updatedProduct.getDosage());
	    existingProduct.setExpiryDate(updatedProduct.getExpiryDate());
	    existingProduct.setPrescriptionRequired(updatedProduct.isPrescriptionRequired());

	    // If new image uploaded, update image
	    if (imageFile != null && !imageFile.isEmpty()) {
	        try {
	            String fileName = imageFile.getOriginalFilename();
	            Path uploadPath = Paths.get("uploads/images");
	            Files.createDirectories(uploadPath);
	            Path filePath = uploadPath.resolve(fileName);
	            Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

	            existingProduct.setImage(fileName);
	        } catch (IOException e) {
	            throw new RuntimeException("Image upload failed", e);
	        }
	    }

	    // Save updated product
	    productRepository.save(existingProduct);
	}

  

	public void deleteProductById(Long id) {
	    productRepository.deleteById(id);
	}

	public void saveProduct(Product product) {
	    productRepository.save(product);
	}



}