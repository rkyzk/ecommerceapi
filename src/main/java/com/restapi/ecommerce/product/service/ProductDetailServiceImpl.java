package com.restapi.ecommerce.product.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.product.entity.ProductDetail;
import com.restapi.ecommerce.product.repository.ProductDetailRepository;

@Service
public class ProductDetailServiceImpl implements ProductDetailService {
	@Autowired
	ProductDetailRepository productDetailRepository;

	/**
	 * Get product details
	 */
	@Override
	public List<ProductDetail> getProductDetail(Long productId) {
		return productDetailRepository
				.findByProductIdOrderByIdAsc(productId);
	}
}
