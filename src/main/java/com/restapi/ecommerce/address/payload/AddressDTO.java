package com.restapi.ecommerce.address.payload;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressDTO {
	private Long addressId;
	@NotBlank
	private String fullname;
	private boolean defaultAddressFlg;
	private boolean shippingAddr;
	private boolean saveAddr;
	@NotBlank
	private String postalCode;
	@NotBlank
	private String prefecture;
	@NotBlank
	private String city;
	@NotBlank
	private String district;
	@NotBlank
	private String streetAddressLine1;

	private String streetAddressLine2;

	private LocalDateTime lastModifiedAt;
}
