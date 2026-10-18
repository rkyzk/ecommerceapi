package com.restapi.ecommerce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.restapi.ecommerce.entity.Address;
import com.restapi.ecommerce.entity.Order;
import com.restapi.ecommerce.entity.User;
import com.restapi.ecommerce.exceptions.ResourceNotFoundException;
import com.restapi.ecommerce.payload.AddressDTO;
import com.restapi.ecommerce.repository.AddressRepository;
import com.restapi.ecommerce.repository.OrderRepository;
import com.restapi.ecommerce.utils.AuthUtil;

import jakarta.transaction.Transactional;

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
	 * add addresses
	 *
	 * @param addressList
	 * @return list of saved addresses
	 */
	@Override
	public List<AddressDTO> addAddresses(List<AddressDTO> addressList) {
		return addressList.stream()
				.map(addrDTO -> {
					Address address = modelMapper.map(addrDTO, Address.class);
					// if user id is set, set user
					if (address.getUser() != null && address.getUser().getUserId() != null) {
						address.setUser(authUtil.loggedinUser());
						// if there are already 3 shipping or billing addresses,
						// delete the stored address whose update date is the oldest
						// and is not the default address.
					    checkAndDeleteAddress(address.getUser().getUserId(), address.isShippingAddress());
					}
					address.setUpdateDate(LocalDateTime.now());
					return modelMapper.map(addressRepository.save(address), AddressDTO.class);
				}).toList();
	}

	/**
	 * get a list of given user's addresses
	 */
	@Override
	public List<AddressDTO> getUserAddresses(User user) {
		List<Address> addresses = addressRepository
				.findByUserUserIdOrderByShippingAddressDescDefaultAddressFlgDescUpdateDateDesc(user.getUserId());
		return addresses.stream()
				.map(address -> modelMapper.map(address, AddressDTO.class))
								.toList();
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
	 * update address
	 */
	@Transactional
	@Override
	public AddressDTO updateAddress(Long addressId, AddressDTO addressDTO) {
		Address addressInDB = addressRepository.findById(addressId)
				.orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
		addressInDB.setFullname(addressDTO.getFullname());
		addressInDB.setDefaultAddressFlg(addressDTO.isDefaultAddressFlg());
		addressInDB.setShippingAddress(addressDTO.isShippingAddress());
		addressInDB.setStreetAddress1(addressDTO.getStreetAddress1());
		addressInDB.setStreetAddress2(addressDTO.getStreetAddress2());
		addressInDB.setStreetAddress3(addressDTO.getStreetAddress3());
		addressInDB.setCity(addressDTO.getCity());
		addressInDB.setPrefecture(addressDTO.getPrefecture());
		addressInDB.setPostalCode(addressDTO.getPostalCode());
		addressInDB.setUpdateDate(LocalDateTime.now());
		Address updatedAddress = addressRepository.save(addressInDB);
		// If defaultAddressFlg is true, update the old default address by setting the flag false.
		if (addressDTO.isDefaultAddressFlg() == true) {
			Long userId = addressDTO.getUser().getUserId();
			Boolean sAddr = addressDTO.isShippingAddress();
			Address oldDefaultAddress = sAddr ?
					addressRepository.findByUserUserIdAndShippingAddressIsTrueAndDefaultAddressFlgIsTrue(userId) :
					addressRepository.findByUserUserIdAndShippingAddressIsFalseAndDefaultAddressFlgIsTrue(userId);
			if (oldDefaultAddress != null) {
				oldDefaultAddress.setDefaultAddressFlg(false);
				addressRepository.save(oldDefaultAddress);
			}
		}
		return modelMapper.map(updatedAddress, AddressDTO.class);
	}

	/**
	 * Delete address.
	 * If the address is present in the orders table,
	 * the address won't be deleted but user id will be set to null
	 * 
	 */
	@Transactional
	@Override
	public String deleteAddress(Long addressId) {
		Address address = addressRepository.findByAddressId(addressId)
				.orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
		// check if the address is present in the orders table
		List<Order> orderList = orderRepository
				.findByShippingAddressAddressIdOrBillingAddressAddressId(addressId, addressId);
		if (orderList.size() == 0) {
		    addressRepository.deleteByAddressId(addressId);
		    logger.info("The address was deleted. Address Id: " + addressId);
		} else {
			address.setUser(null);
			addressRepository.save(address);
			logger.info("The user id of the address was set to null.");
		}
		return msg001 + addressId;
	}

	/**
	 * Check if there are 3 shipping or billing addresses in the DB.
	 * If there are, delete the address which is not the default address and
	 * whose update date is the oldest. 
	 *
	 * @param userId
	 */
	private void checkAndDeleteAddress(Long userId, boolean shippingAddress) {
		// get address list (shipping or billing)
		List<Address> addressList = addressRepository
				.findByUserUserIdAndShippingAddressOrderByDefaultAddressFlgDescUpdateDateAsc(userId, shippingAddress);
		if (addressList.size() < 3) return;
		// if there are 3 addresses in the DB, delete the address
		// which is not the default address and whose upadte date is the oldest.
		for (Address addr : addressList) {
			// if the deafult address flg is true, keep the address.
			if (addr.isDefaultAddressFlg()) continue;
            deleteAddress(addr.getAddressId());	
            return;
		}
	}
}
