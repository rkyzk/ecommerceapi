package com.restapi.ecommerce.product.service;

import java.util.List;

import com.restapi.ecommerce.product.entity.ProductDetail;

public interface ProductDetailService {
	List<ProductDetail> getProductDetail(Long productId);
}
