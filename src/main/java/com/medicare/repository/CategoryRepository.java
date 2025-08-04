package com.medicare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.medicare.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> 
{
	List<Category> findAll();
    boolean existsByName(String name);

    
    Category getCategoryById(Long id);
    
    

}
