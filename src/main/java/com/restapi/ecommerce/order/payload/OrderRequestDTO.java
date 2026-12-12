package com.restapi.ecommerce.order.payload;

import com.restapi.ecommerce.address.payload.AddressDTO;
import com.restapi.ecommerce.cart.payload.CartDTO;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {
	@NotNull
	private AddressDTO shippingAddressDTO;
	private AddressDTO billingAddressDTO;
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

	private boolean isShippingAddrEdited;
	private boolean isBillingAddrEdited;

}
