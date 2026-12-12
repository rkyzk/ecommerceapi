package com.restapi.ecommerce.address.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.address.entity.Address;
import com.restapi.ecommerce.address.payload.AddressDTO;
import com.restapi.ecommerce.address.repository.AddressRepository;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.exceptions.ResourceNotFoundException;
import com.restapi.ecommerce.order.payload.OrderRequestDTO;
import com.restapi.ecommerce.order.repository.OrderRepository;
import com.restapi.ecommerce.utils.AuthUtil;

/** address service implementation */
@Service
public class AddressServiceImpl implements AddressService {
	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private AuthUtil authUtil;

	@Value("${msg.address.service001}")
	private String msg001;

	private static final Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);

	/**
	 * save addresses
	 *
	 * @param addressList
	 * @return list of saved addresses
	 */
	@Override
	public List<AddressDTO> saveAddresses(OrderRequestDTO orderRequestDto) {
		User user = authUtil.loggedinUser();
		List<Address> addressList = new ArrayList<>();
		if (orderRequestDto.getShippingAddressDTO().isSaveAddrFlg()) {
			if (orderRequestDto.getShippingAddressDTO().getAddressId() == null) {
				// if a new address will be registered, delete old addresses
				// in case more than 5 addresses are registered.
				checkAndDeleteAddress(user.getUserId(), true, 5); // true for shipping address
			} else {
				orderRequestDto.getShippingAddressDTO().setLastModifiedAt(LocalDateTime.now());
			}
			addressList.add(modelMapper.map(orderRequestDto.getShippingAddressDTO(), Address.class));
		}
		if (orderRequestDto.getBillingAddressDTO() != null && orderRequestDto.getBillingAddressDTO().isSaveAddrFlg()) {
			if (orderRequestDto.getBillingAddressDTO().getAddressId() == null) {
				// if a new address will be registered, delete old addresses
				// in case more than 5 addresses are registered.
				checkAndDeleteAddress(user.getUserId(), false, 5); // false for billing address
			} else {
				orderRequestDto.getBillingAddressDTO().setLastModifiedAt(LocalDateTime.now());
			}
			addressList.add(modelMapper.map(orderRequestDto.getBillingAddressDTO(), Address.class));
		}
		addressList = addressRepository.saveAll(addressList);
		return addressList.stream().map(address -> modelMapper.map(address, AddressDTO.class)).toList();
	}

	/**
	 * get a list of given user's addresses
	 */
	@Override
	public List<AddressDTO> getUserAddresses(User user) {
		List<Address> addresses = addressRepository
				.findByUserUserIdOrderByShippingAddressDescDefaultAddressFlgDescUpdateDateDesc(user.getUserId());
		return addresses.stream().map(address -> modelMapper.map(address, AddressDTO.class)).toList();
	}

	/**
	 * get address by address id
	 */
	@Override
	public AddressDTO getAddress(Long addressId) {
		Address address = addressRepository.findById(addressId)
				.orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
		return modelMapper.map(address, AddressDTO.class);
	}

	/**
	 * Set deleteAt of the address.
	 * 
	 * @param addressId
	 * @return message
	 * @throws ResourceNotFoundException
	 */
	@Override
	public String deleteAddress(Long addressId) {
		// updated deletedAt of the address
		addressRepository.updateDeletedAt(addressId, LocalDateTime.now())
				.orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
		logger.info("Deleted date was set. Address Id: " + addressId);
		return msg001 + addressId;
	}

	/**
	 * Check if there are more shipping or billing addresses stored than the max
	 * limit in the DB. If there are, delete the address which is not the default
	 * address and whose update date is the oldest.
	 *
	 * @param userId
	 * @param shippingAddress
	 * @param max             number of addresses that can be stored in the DB
	 */
	private void checkAndDeleteAddress(Long userId, boolean shippingAddress, int max) {
		// get address list (shipping or billing)
		List<Address> addressList = addressRepository
				.findByUserUserIdAndShippingAddressOrderByDefaultAddressFlgDescUpdateDateAsc(userId, shippingAddress);
		if (addressList.size() < max)
			return;
		// if there are more addresses than the max limit in the DB, delete the address
		// which is not the default address and whose upadte date is the oldest.
		for (Address addr : addressList) {
			// if the deafult address flg is true, keep the address.
			if (addr.isDefaultAddressFlg())
				continue;
			deleteAddress(addr.getAddressId());
			return;
		}
	}
}
