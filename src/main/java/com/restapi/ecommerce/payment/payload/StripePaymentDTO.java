package com.restapi.ecommerce.payment.payload;

import lombok.Data;

@Data
public class StripePaymentDTO {
	private Long amount;
	private String currency;
}
