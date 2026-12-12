package com.restapi.ecommerce.order.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.address.repository.AddressRepository;
import com.restapi.ecommerce.address.service.AddressService;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.payload.CartDTO;
import com.restapi.ecommerce.cart.repository.CartItemRepository;
import com.restapi.ecommerce.cart.service.CartService;
import com.restapi.ecommerce.order.entity.Order;
import com.restapi.ecommerce.order.payload.OrderDTO;
import com.restapi.ecommerce.order.payload.OrderRequestDTO;
import com.restapi.ecommerce.order.payload.OrderResponse;
import com.restapi.ecommerce.order.repository.OrderRepository;
import com.restapi.ecommerce.payment.entity.Payment;
import com.restapi.ecommerce.payment.repository.PaymentRepository;
import com.restapi.ecommerce.product.entity.CompositePrimaryKey;
import com.restapi.ecommerce.product.entity.Product;
import com.restapi.ecommerce.product.entity.SalesCount;
import com.restapi.ecommerce.product.repository.ProductRepository;
import com.restapi.ecommerce.product.repository.SalesCountRepository;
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

	@Transactional
	@Override
	public OrderDTO placeOrder(OrderRequestDTO orderRequestDTO) {

		LocalDateTime currTime = LocalDateTime.now();
		// check product stock and insert into cart table
		CartDTO savedCart = cartService.saveCart(orderRequestDTO.getCartDTO(), currTime);
		// save addresses
		if (orderRequestDTO.getShippingAddressDTO().isSaveAddrFlg()
				|| (orderRequestDTO.getBillingAddressDTO() != null
						&& orderRequestDTO.getBillingAddressDTO().isSaveAddrFlg())) {
			addressService.saveAddresses(orderRequestDTO);
		}
		// save order and return order DTO
		return saveOrder(orderRequestDTO, savedCart, currTime);
	}

	private Payment savePayment(OrderRequestDTO orderRequestDTO) {

		Payment payment = new Payment(orderRequestDTO.getPgPaymentId(), orderRequestDTO.getPgStatus(),
				orderRequestDTO.getPgResponseMessage(), orderRequestDTO.getPgName());
		return paymentRepository.save(payment);
	}

	private OrderDTO saveOrder(OrderRequestDTO orderRequestDTO, CartDTO savedCart, LocalDateTime currTime) {

		Payment payment = savePayment(orderRequestDTO);
		Order newOrder = new Order(currTime,
				savedCart,
				authUtil.loggedinUser(),
				payment,
				orderRequestDTO.getShippingAddressDTO(),
				orderRequestDTO.getBillingAddressDTO());
//		Order placedOrder = orderRepository.save(newOrder);
//		OrderDTO placedOrderDTO = modelMapper.map(placedOrder, OrderDTO.class);
//		return placedOrderDTO;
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

	/**
	 * Update sales count
	 *
	 * @param product
	 * @param quantity
	 */
	private void updateSalesQuantity(Product product, int quantity) {
		LocalDate date = LocalDate.now();
		SalesCount salesCnt = salesCountRepository.findById(new CompositePrimaryKey(product, date))
				.orElse(salesCountRepository.save(new SalesCount(product, date, quantity)));
		if (salesCnt != null) {
			salesCnt.setQuantity((salesCnt.getQuantity() + quantity));
			salesCountRepository.save(salesCnt);
		}
	}
}
