package com.restapi.ecommerce.order.entity;

import java.time.LocalDateTime;

import com.restapi.ecommerce.address.entity.Address;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.payment.entity.Payment;
import com.restapi.ecommerce.review.entity.Review;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="orders")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Order {
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	private Long orderId;
	private LocalDateTime orderedDate;
	private String orderStatus;

	@OneToOne
	@JoinColumn(name="cart_id")
	@NotNull
	private Cart cart;

	@ManyToOne
	@JoinColumn(name="user_id")
	private User user;

	@OneToOne
	@JoinColumn(name="payment_id")
	private Payment payment;

	@ManyToOne
	@JoinColumn(name="shipping_address_id")
	@NotNull
	private Address shippingAddress;

	@ManyToOne
	@JoinColumn(name="billing_address_id")
	private Address billingAddress;

	@OneToOne
	@JoinColumn(name="review_id")
	private Review review;

	public Order(LocalDateTime orderedDate, Cart cart, User user, Payment payment,
			Address shippingAddress, Address billingAddress) {

		this.orderedDate = orderedDate;
		this.orderStatus = "placed";
		this.cart = cart;
		this.user = user;
		this.payment = payment;
		this.shippingAddress = shippingAddress;
		this.billingAddress = billingAddress;
	}
}
