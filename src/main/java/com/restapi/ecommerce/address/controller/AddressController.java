package com.restapi.ecommerce.address.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restapi.ecommerce.address.payload.AddressDTO;
import com.restapi.ecommerce.address.service.AddressService;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.utils.AuthUtil;

/**
 * Controller for selecting, inserting, updating, deleting addresses
 */
@RestController
@RequestMapping("/api")
public class AddressController {
	@Autowired
	AddressService addressService;

	@Autowired
	AuthUtil authUtil;

	/**
	 * Select and return the address list of the current user
	 *
	 * @return list of addresses
	 */
	@GetMapping("/user/addresses")
	public ResponseEntity<List<AddressDTO>> getUserAddresses() {
		User user = authUtil.loggedinUser();
		List<AddressDTO> list = addressService.getUserAddresses(user);
		return new ResponseEntity<> (list, HttpStatus.OK);
	}

	/**
	 * select and return address by id
	 *
	 * @param addressId
	 * @return addressDTO
	 */
	@GetMapping("/addresses/{addressId}")
	public ResponseEntity<AddressDTO> getAddress(@PathVariable Long addressId) {
		AddressDTO addedDTO = addressService.getAddress(addressId);
		return new ResponseEntity<> (addedDTO, HttpStatus.OK);
	}
}
