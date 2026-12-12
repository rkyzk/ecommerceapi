package com.restapi.ecommerce.cart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.cart.payload.CartDTO;
import com.restapi.ecommerce.cart.repository.CartItemRepository;
import com.restapi.ecommerce.cart.repository.CartRepository;
import com.restapi.ecommerce.exceptions.APIException;
import com.restapi.ecommerce.exceptions.ResourceNotFoundException;
import com.restapi.ecommerce.product.entity.Product;
import com.restapi.ecommerce.product.repository.ProductRepository;
import com.restapi.ecommerce.utils.AuthUtil;

/** cart service implementation */
@Service
public class CartServiceImpl implements CartService {
	@Autowired
	CartRepository cartRepository;

	@Autowired
	ProductRepository productRepository;

	@Autowired
	CartItemRepository cartItemRepository;

	@Autowired
	ModelMapper modelMapper;

	@Autowired
	AuthUtil authUtil;

	@Value("${msg.cart.service001}")
	private String msg001;

	@Value("${msg.cart.service002}")
	private String msg002;

	@Value("${msg.cart.service003}")
	private String msg003;

	@Value("${msg.cart.service004}")
	private String msg004;

	@Value("${msg.cart.service005}")
	private String msg005;

	/**
	 * check product stock and save cart
	 * 
	 * @param cartDto
	 */
	public CartDTO saveCart(CartDTO cartDto, LocalDateTime currTime) {

		// check product stock and update the product stock
		// if any product is left fewer than demanded, throw an exception send error
		// messages.
		List<String> errorMessages = cartDto.getCartItems().stream()
				.map(item -> checkProductStock(item.getProduct().getId(), item.getQuantity())).filter(Objects::nonNull)
				.toList();
		if (errorMessages.size() > 0) {
			throw new APIException(errorMessages);
		}
		// save cart and return saved cart dto
		return saveCartAndCartItems(cartDto, currTime);
	}

	/**
	 * check product stock and update the product stock if any product is left fewer
	 * than demanded, throw an exception and send error messages.
	 * 
	 * @param productId
	 * @param quantity
	 * @return error message
	 */
	private String checkProductStock(Long productId, int quantity) {
		Optional<Product> product = productRepository.findById(productId);
		if (product == null) {
			return "Product id: " + productId + " was not found.";
		}
		if (product.get().getStock() == 0) {
			return product.get().getProductName() + " (Product ID: " + productId + ") is out of stock.";
		}
		if (product.get().getStock() < quantity) {
			return "We have only " + product.get().getStock() + " left in the stock.";
		}
		// update product stock
		productRepository.updateProductStock(productId, product.get().getStock() - quantity);
		return null;
	}

	/**
	 * Insert cart items, set total price and the ordered date time, and save the
	 * cart object
	 *
	 * @param productId
	 * @param quantity
	 * @return saved cartDTO
	 */
	private CartDTO saveCartAndCartItems(CartDTO cartDto, LocalDateTime currTime) {

		cartDto.getCartItems().stream().map(item -> cartItemRepository.save(item));
		cartDto.setTotalPrice(getTotalPrice(cartDto));
		cartDto.setOrderedAt(currTime);
		return modelMapper.map(cartRepository.save(modelMapper.map(cartDto, Cart.class)), CartDTO.class);
	}

	/**
	 * update the total price of a given cart
	 * 
	 * @param cartDto
	 * @return total price of the cart
	 */
	public Double getTotalPrice(CartDTO cartDto) {
		return cartDto.getCartItems().stream().map(item -> item.getProduct().getPrice() * item.getQuantity())
				.reduce(0.0, Double::sum);

	}

	/**
	 * get all carts
	 *
	 * return list of carts
	 */
	@Override
	public List<CartDTO> getAllCarts() {
		List<Cart> carts = cartRepository.findAllByOrderedAtIsNull();
		List<CartDTO> cartDTOs = carts.stream().map(cart -> {
			CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
			return cartDTO;
		}).collect(Collectors.toList());
		return cartDTOs;
	}

	/**
	 * Return cart of logged-in user
	 * 
	 * @return cart data
	 */
	@Override
	public CartDTO getCartByUser() {
		User user = authUtil.loggedinUser();
		Cart cart = cartRepository.findCartByUserUserIdAndOrderedAtIsNull(user.getUserId());
		if (cart == null) {
			throw new ResourceNotFoundException("Cart", "user", user.getUsername());
		}
		CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
		return cartDTO;
	}

	/**
	 * If the user already has a cart, return it. Otherwise create one and return
	 * it.
	 * 
	 * @return cart object
	 */
	public Cart getCart() {
		Cart cart = cartRepository.findCartByUserUserIdAndOrderedAtIsNull(authUtil.loggedinUser().getUserId());
		if (cart == null) {
			cart = new Cart(authUtil.loggedinUser());
			cartRepository.save(cart);
		}
		return cart;
	}
}
