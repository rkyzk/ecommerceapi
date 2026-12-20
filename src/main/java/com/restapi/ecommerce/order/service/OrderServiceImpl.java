package com.restapi.ecommerce.order.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.address.payload.OrderAddressDTO;
import com.restapi.ecommerce.address.repository.AddressRepository;
import com.restapi.ecommerce.address.service.AddressService;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.cart.repository.CartItemRepository;
import com.restapi.ecommerce.cart.repository.SalesCountRepository;
import com.restapi.ecommerce.cart.service.CartService;
import com.restapi.ecommerce.order.entity.Order;
import com.restapi.ecommerce.order.payload.OrderDTO;
import com.restapi.ecommerce.order.payload.OrderRequestDTO;
import com.restapi.ecommerce.order.payload.OrderResponse;
import com.restapi.ecommerce.order.repository.OrderRepository;
import com.restapi.ecommerce.payment.entity.Payment;
import com.restapi.ecommerce.payment.repository.PaymentRepository;
import com.restapi.ecommerce.product.repository.ProductRepository;
import com.restapi.ecommerce.utils.AuthUtil;

import jakarta.transaction.Transactional;

/** order service implementation */
@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	OrderRepository orderRepository;

	@Autowired
	CartService cartService;

	@Autowired
	CartItemRepository cartItemRepository;

	@Autowired
	AddressRepository addressRepository;

	@Autowired
	PaymentRepository paymentRepository;

	@Autowired
	ProductRepository productRepository;

	@Autowired
	SalesCountRepository salesCountRepository;

	@Autowired
	AuthUtil authUtil;

	@Autowired
	ModelMapper modelMapper;

	@Autowired
	AddressService addressService;

	/**
	 * Place order.
	 * 
	 * @param orderRequestDto
	 * @return placed order data
	 */
	@Transactional
	@Override
	public OrderDTO placeOrder(OrderRequestDTO orderRequestDto) {

		LocalDateTime currTime = LocalDateTime.now();
		// Check product stock, update product stock and sales_count, and insert cart
		// data into Carts table.
		Cart savedCart = cartService.saveCart(orderRequestDto.getCartDTO(), currTime);

		// Save or update addresses if saveAddrFlg is true.
		// If stored addresses will be used, set the data to orderRequestDto.
		addressService.resolveAndPersistAddresses(orderRequestDto);

		// save order and return order DTO
		return saveOrder(orderRequestDto, savedCart, currTime);
	}

	/**
	 * Insert order data to Orders table and return saved order data.
	 * 
	 * @param orderRequestDTO
	 * @param savedCart
	 * @param currTime
	 * @return saved OrderDTO instance
	 */
	private OrderDTO saveOrder(OrderRequestDTO orderRequestDTO, Cart savedCart, LocalDateTime currTime) {

		Payment payment = savePayment(orderRequestDTO);

		Order newOrder = new Order(currTime,
				savedCart,
				authUtil.loggedinUser(),
				payment,
				modelMapper.map(orderRequestDTO.getShippingAddressDTO(), OrderAddressDTO.class),
				modelMapper.map(orderRequestDTO.getBillingAddressDTO(), OrderAddressDTO.class));
		Order placedOrder = orderRepository.save(newOrder);
		OrderDTO orderDTO = modelMapper.map(placedOrder, OrderDTO.class);
		if (orderRequestDTO.getShippingAddressDTO().isSaveAddr()) {
			orderDTO.setShippingAddress(orderRequestDTO.getShippingAddressDTO());
		}
		if (orderRequestDTO.getBillingAddressDTO().isSaveAddr()) {
			orderDTO.setBillingAddress(orderRequestDTO.getBillingAddressDTO());
		}
		return orderDTO;
	}

	/**
	 * Insert payment information and return the saved Payment instance.
	 * 
	 * @param orderRequestDto
	 * @return saved Payment instance
	 */
	private Payment savePayment(OrderRequestDTO orderRequestDto) {

		Payment payment = new Payment(orderRequestDto.getPgPaymentId(), orderRequestDto.getPgStatus(),
				orderRequestDto.getPgResponseMessage(), orderRequestDto.getPgName());
		return paymentRepository.save(payment);
	}

	/**
	 * Get current user's order list
	 * 
	 * @param userId: user id
	 * @return order history
	 */
	@Override
	public OrderResponse getUserOrderList(Integer pageNumber, Integer pageSize, String sortOrder) {
		User user = authUtil.loggedinUser();
		String sortBy = "orderDate";

		Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
				: Sort.by(sortBy).descending();
		Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
		Page<Order> orderPage = orderRepository.findByUserUserId(user.getUserId(), pageDetails);
		List<Order> orders = orderPage.getContent();
		if (orders.isEmpty())
			return null;
		List<OrderDTO> orderDTOs = orders.stream().map(order -> modelMapper.map(order, OrderDTO.class)).toList();
		OrderResponse response = new OrderResponse();
		response.setContent(orderDTOs);
		// set pagination data
		response.setPageNumber(orderPage.getNumber());
		response.setPageSize(orderPage.getSize());
		response.setTotalElements(orderPage.getTotalElements());
		response.setTotalPages(orderPage.getTotalPages());
		response.setLastPage(orderPage.isLast());
		return response;
	}
}
