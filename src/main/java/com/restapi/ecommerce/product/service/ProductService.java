package com.restapi.ecommerce.product.service;

import java.util.List;

import com.restapi.ecommerce.product.payload.ProductDTO;
import com.restapi.ecommerce.product.payload.ProductResponse;

/** product service interface */
public interface ProductService {
	public ProductResponse getProducts(Integer pageNumber, Integer pageSize,
			String sortBy, String sortOrder, String keywords, String categoryId, String colors);
	public ProductDTO addProduct(Long categoryId, ProductDTO productDTO);
	public ProductDTO updateProduct(ProductDTO productDTO, Long prodId);
	public ProductDTO deleteProduct(Long prodId);
	public ProductResponse getProductsByCategory(Long categoryId, Integer pageNumber,
			Integer pageSize, String sortBy, String sortOrder);
//	public ProductResponse searchProductsByKeywords(String keywords,
//			Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
	public List<ProductDTO> getFeaturedProducts();
}