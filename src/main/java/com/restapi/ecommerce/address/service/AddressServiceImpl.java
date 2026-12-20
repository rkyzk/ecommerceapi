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
import com.restapi.ecommerce.utils.AuthUtil;

/** address service implementation */
@Service
public class AddressServiceImpl implements AddressService {

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private AddressRepository addressRepository;

	@Autowired
	private AuthUtil authUtil;

	@Value("${msg.address.service001}")
	private String msg001;

	private static final Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);

	/**
	 * Save or update addresses if saveAddrFlg is true. If OrderRequestDTO instance
	 * doesn't include address data, fetch them and set the data to orderRequestDto.
	 * 
	 * @param orderRequestDto
	 */
	@Override
	public void resolveAndPersistAddresses(OrderRequestDTO orderRequestDto) {

		if (orderRequestDto.getShippingAddressDTO().isSaveAddr() ||
				orderRequestDto.getBillingAddressDTO().isSaveAddr()) {
			// If shipping and/or billing addresses are to be saved, save them.
			saveAddresses(orderRequestDto);
		}

		// If shipping and/or billing addresses are to be fetched from the DB, fetch
		// them and set them to OrderRequestDto
		boolean needShippingAddr = orderRequestDto.getShippingAddressDTO().getAddressId() > 0
				&& orderRequestDto.getShippingAddressDTO().getFullname() == null;
		boolean needBillingAddr = orderRequestDto.getBillingAddressDTO().getAddressId() > 0
				&& orderRequestDto.getBillingAddressDTO().getFullname() == null;
		if (needShippingAddr || needBillingAddr) {
			setAddressToOrderRequestDto(orderRequestDto,
					needShippingAddr ? orderRequestDto.getShippingAddressDTO().getAddressId() : null,
					needBillingAddr ? orderRequestDto.getBillingAddressDTO().getAddressId() : null);
		}
	}

	/**
	 * Get shipping address and/or billings address and set them to OrderRequestDTO
	 * instance.
	 * 
	 * @param orderRequestDto
	 * @param userId
	 * @param shippingAddrId
	 * @param billingAddrId
	 */
	private void setAddressToOrderRequestDto(OrderRequestDTO orderRequestDto, Long shippingAddrId, Long billingAddrId) {

		User user = authUtil.loggedinUser();

		// get user's address list
		List<Address> addressList = addressRepository.findByUserUserIdAndDeletedAtIsNull(user.getUserId());
		addressList.forEach(address -> {
			if (shippingAddrId != null && address.getAddressId() == shippingAddrId) {
				// set shipping address to orderRequestDTO
				orderRequestDto.setShippingAddressDTO(modelMapper.map(address, AddressDTO.class));
			}
			if (billingAddrId != null && address.getAddressId() == billingAddrId) {
				// set billing address to orderRequestDTO
				orderRequestDto.setBillingAddressDTO(modelMapper.map(address, AddressDTO.class));
			}
		});

		// If shipping and/or billing addresses with the given Address IDs are not found
		// in the Addresses table, throw a ResourceNotFoundException
		String notFoundAddrIds = null;
		if (shippingAddrId != null && orderRequestDto.getShippingAddressDTO().getFullname() == null) {
			notFoundAddrIds = shippingAddrId.toString();
		}
		if (billingAddrId != null && orderRequestDto.getBillingAddressDTO().getFullname() == null) {
			notFoundAddrIds += ", " + billingAddrId.toString();
		}
		if (notFoundAddrIds != null) {
			throw new ResourceNotFoundException("Address(es)", "Address ID(s)", notFoundAddrIds);
		}
	}

	/**
	 * save addresses
	 *
	 * @param addressList
	 * @return list of saved addresses
	 */
	private void saveAddresses(OrderRequestDTO orderRequestDto) {
		User user = authUtil.loggedinUser();
		List<Address> addressList = new ArrayList<>();
		if (orderRequestDto.getShippingAddressDTO().isSaveAddr()) {
			if (orderRequestDto.getShippingAddressDTO().getAddressId() != 0) {
				// if a new address will be registered, delete old addresses
				// in case more than 5 addresses are registered.
				checkAndDeleteAddress(user.getUserId(), true, 5); // true for shipping address
			} else {
				orderRequestDto.getShippingAddressDTO().setLastModifiedAt(LocalDateTime.now());
			}
			addressList.add(modelMapper.map(orderRequestDto.getShippingAddressDTO(), Address.class));
		}
		if ( orderRequestDto.getBillingAddressDTO().isSaveAddr()) {
			if (orderRequestDto.getBillingAddressDTO().getAddressId() != 0) {
				// if a new address will be registered, delete old addresses
				// in case more than 5 addresses are registered.
				checkAndDeleteAddress(user.getUserId(), false, 5); // false for billing address
			} else {
				orderRequestDto.getBillingAddressDTO().setLastModifiedAt(LocalDateTime.now());
			}
			addressList.add(modelMapper.map(orderRequestDto.getBillingAddressDTO(), Address.class));
		}
		addressList = addressRepository.saveAll(addressList);
		// set address ID to order Request DTO
		addressList.forEach(address -> {
			if (address.isShippingAddr()) {
				orderRequestDto.getShippingAddressDTO().setAddressId(address.getAddressId());
			} else {
				orderRequestDto.getBillingAddressDTO().setAddressId(address.getAddressId());
		    }
		});
	}

	/**
	 * get a list of given user's addresses
	 */
	@Override
	public List<AddressDTO> getUserAddresses(User user) {
		List<Address> addresses = addressRepository
				.findByUserUserIdOrderByShippingAddrDescDefaultAddressFlgDescLastModifiedAtDesc(user.getUserId());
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
				.findByUserUserIdAndShippingAddrOrderByDefaultAddressFlgDescLastModifiedAtAsc(userId,
						shippingAddress);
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
