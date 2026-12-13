package com.restapi.ecommerce.address.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restapi.ecommerce.address.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

	public Optional<Address> findByUserUserIdAndShippingAddressIsTrue(Long userId);

	public Optional<Address> findByAddressId(Long addressId);

	public Address findByUserUserIdAndShippingAddressIsFalse(Long userId);

	public Address findByUserUserIdAndShippingAddressIsTrueAndDefaultAddressFlgIsTrue(Long userId);

	public Address findByUserUserIdAndShippingAddressIsFalseAndDefaultAddressFlgIsTrue(Long userId);

	public List<Address> findByUserUserIdOrderByShippingAddressDescDefaultAddressFlgDescUpdateDateDesc(Long userId);

	public List<Address> findByUserUserIdAndShippingAddressOrderByDefaultAddressFlgDescUpdateDateAsc(Long userId, boolean shippingAddress);

	public List<Address> findByUserIdAndDeletedAtIsNull(Long userId);

	@Modifying
    @Query("UPDATE Addresses a SET a.deleted_at = :date WHERE a.address_id = :id")
	public Optional<Address> updateDeletedAt(@Param("address_id") Long id, 
                            @Param("deleted_at") LocalDateTime date);
}
