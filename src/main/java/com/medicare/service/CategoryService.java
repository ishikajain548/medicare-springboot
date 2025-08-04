package com.medicare.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.Category;
import com.medicare.repository.CategoryRepository;

@Service
public class CategoryService{


    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public boolean addCategory(String name, String imageFileName) {
        if (categoryRepository.existsByName(name)) {
            return false;
        }
        Category category = new Category();
        category.setName(name);
        category.setImage(imageFileName);  // Save original filename
        categoryRepository.save(category);
        return true;
    }


    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
    
    
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
    }

   
    public void saveCategory(Category category) {
        categoryRepository.save(category);
    }

}
