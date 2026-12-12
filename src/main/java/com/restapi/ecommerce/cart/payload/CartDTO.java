package com.restapi.ecommerce.cart.payload;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.CartItem;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDTO {
	private Long cartId;

	private User user;

	private Set<CartItem> cartItems = new HashSet<>();

	private Double totalPrice = 0.0;

	private LocalDateTime orderedAt;
}
