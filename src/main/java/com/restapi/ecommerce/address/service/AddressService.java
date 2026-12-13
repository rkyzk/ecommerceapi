package com.restapi.ecommerce.address.service;

import java.util.List;

import com.restapi.ecommerce.address.payload.AddressDTO;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.order.payload.OrderRequestDTO;

/** address service interface */
public interface AddressService {

	public void resolveAndPersistAddresses(OrderRequestDTO orderRequestDto);
	List<AddressDTO> getUserAddresses(User user);

	AddressDTO getAddress(Long addressId);
	String deleteAddress(Long addressId);
}
