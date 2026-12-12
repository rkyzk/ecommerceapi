package com.restapi.ecommerce.order.payload;

import com.restapi.ecommerce.cart.payload.CartDTO;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO2 {
	@NotNull
	private Long shippingAddressId;
	private Long billingAddressId;
	@NotNull
	private CartDTO cartDTO;
	@NotNull
	private String pgName;
	@NotNull
    private String pgPaymentId;
	@NotNull
    private String pgStatus;
	@NotNull
    private String pgResponseMessage;
}
