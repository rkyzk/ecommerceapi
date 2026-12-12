package com.restapi.ecommerce.order.service;

import com.restapi.ecommerce.payment.payload.StripePaymentDTO;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

/** stripe service interface */
public interface StripeService {
	PaymentIntent paymentIntent(StripePaymentDTO stripePaymentDto) throws StripeException;
}
