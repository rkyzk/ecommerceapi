package com.restapi.ecommerce.order.entity;

import java.time.LocalDateTime;

import com.restapi.ecommerce.address.payload.OrderAddressDTO;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.cart.entity.Cart;
import com.restapi.ecommerce.payment.entity.Payment;
import com.restapi.ecommerce.review.entity.Review;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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

	@Embedded
	@AttributeOverrides({
		@AttributeOverride(
                name = "fullname", 
                column = @Column(name = "shipping_fullname")
        ),
		@AttributeOverride(
                name = "postalCode", 
                column = @Column(name = "shipping_postal_code")
        ),
		@AttributeOverride(
                name = "prefecture", 
                column = @Column(name = "shipping_prefecture")
        ),
        @AttributeOverride(
                name = "city", 
                column = @Column(name = "shipping_city")
        ),
        @AttributeOverride(
                name = "district", 
                column = @Column(name = "shipping_district")
        ),
        @AttributeOverride(
                name = "streetAddressLine1", 
                column = @Column(name = "shipping_street_address_line1")
        ),
        @AttributeOverride(
                name = "streetAddressLine2", 
                column = @Column(name = "shipping_street_address_line2")
        )
    })
	private OrderAddressDTO shippingAddress;

	@Embedded
	@AttributeOverrides({
		@AttributeOverride(
                name = "fullname", 
                column = @Column(name = "billing_fullname")
        ),
		@AttributeOverride(
                name = "postalCode", 
                column = @Column(name = "billing_postal_code")
        ),
		@AttributeOverride(
                name = "prefecture", 
                column = @Column(name = "billing_prefecture")
        ),
        @AttributeOverride(
                name = "city", 
                column = @Column(name = "billing_city")
        ),
        @AttributeOverride(
                name = "district", 
                column = @Column(name = "billing_district")
        ),
        @AttributeOverride(
                name = "streetAddressLine1", 
                column = @Column(name = "billing_street_address_line1")
        ),
        @AttributeOverride(
                name = "streetAddressLine2", 
                column = @Column(name = "billing_street_address_line2")
        )
    })
	private OrderAddressDTO billingAddress;

	@OneToOne
	@JoinColumn(name="review_id")
	private Review review;

	public Order(LocalDateTime orderedDate, @NotNull Cart cart, User user, Payment payment,
			OrderAddressDTO shippingAddress, OrderAddressDTO billingAddress) {
		super();
		this.orderedDate = orderedDate;
		this.cart = cart;
		this.user = user;
		this.payment = payment;
		this.shippingAddress = shippingAddress;
		this.billingAddress = billingAddress;
	}
}
