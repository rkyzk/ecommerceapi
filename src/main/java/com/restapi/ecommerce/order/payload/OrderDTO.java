package com.restapi.ecommerce.order.payload;

import java.time.Instant;

import com.restapi.ecommerce.address.entity.Address;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.payment.payload.PaymentDTO;
import com.restapi.ecommerce.review.entity.Review;

import lombok.Data;

@Data
public class OrderDTO {
	private Long orderId;
	private Instant orderDate;
	private String orderStatus;
	private Cart cart;
	private User user;
	private PaymentDTO paymentDTO;
	private Review review;
	private Address shippingAddress;
	private Address billingAddress;
}
