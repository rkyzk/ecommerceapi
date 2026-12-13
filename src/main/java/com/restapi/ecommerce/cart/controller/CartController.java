package com.restapi.ecommerce.cart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restapi.ecommerce.cart.payload.CartDTO;
import com.restapi.ecommerce.cart.service.CartService;

/**
 * Controller that handles getting/updating cart data
 * 
 * @author reikoyazaki
 *
 */
@RestController
@RequestMapping("/api")
public class CartController {

	@Autowired
	CartService cartService;

	/**
	 * get a list of carts
	 *
	 * @return list of carts
	 */
	@GetMapping("/carts")
	public ResponseEntity<List<CartDTO>> getAllCarts() {
		List<CartDTO> carts = cartService.getAllCarts();
		return new ResponseEntity<>(carts, HttpStatus.FOUND);
	}

	/**
	 * get cart data of the logged in user.
	 * 
	 * @return cartDTO
	 */
	@GetMapping("/carts/user/cart")
	public ResponseEntity<CartDTO> getCartByUser() {
		CartDTO cartDTO = cartService.getCartByUser();
		return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.FOUND);
		
	}
}
