package com.restapi.ecommerce.cart.service;

import java.time.LocalDateTime;
import java.util.List;

import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.cart.payload.CartDTO;

/** cart service interface */
public interface CartService {

	public Cart saveCart(CartDTO cartDto, LocalDateTime currTime);

	public List<CartDTO> getAllCarts();

	public CartDTO getCartByUser();

}
