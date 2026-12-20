package com.restapi.ecommerce.order.payload;

import java.time.LocalDateTime;

import com.restapi.ecommerce.address.payload.AddressDTO;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.review.entity.Review;

import lombok.Data;

@Data
public class OrderDTO {

	private Long orderId;
	private LocalDateTime orderedDate;
	private String orderStatus;
	private Cart cart;
	private User user;
	private Review review;

	private AddressDTO shippingAddress;
	private AddressDTO billingAddress;

}
