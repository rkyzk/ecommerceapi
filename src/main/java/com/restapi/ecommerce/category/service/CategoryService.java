package com.restapi.ecommerce.category.service;

import com.restapi.ecommerce.category.payload.CategoryDTO;
import com.restapi.ecommerce.category.payload.CategoryResponse;

/** category service interface */
public interface CategoryService {
	public CategoryResponse getCategories(Integer pageNumber, Integer pageSize,
			String sortBy, String sortOrder);
	public CategoryDTO createCategory(CategoryDTO categoryDTO);
	public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId);
	public void deleteCategory(Long categoryId);
}
