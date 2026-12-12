package com.restapi.ecommerce.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restapi.ecommerce.category.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>{
	public Category findById(long categoryId);
}
