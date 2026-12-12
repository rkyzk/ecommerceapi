package com.restapi.ecommerce.order.service;

import com.restapi.ecommerce.order.payload.OrderDTO;
import com.restapi.ecommerce.order.payload.OrderRequestDTO;
import com.restapi.ecommerce.order.payload.OrderResponse;

import jakarta.transaction.Transactional;

/** order service interface */
public interface OrderService {
//	@Transactional
//	OrderDTO placeOrder(OrderRequestDTO2 orderRequestDTO);

	@Transactional
	OrderDTO placeOrder(OrderRequestDTO orderRequestDTO);

	OrderResponse getUserOrderList(Integer pageNumber, Integer pageSize, String sortOrder);
}
