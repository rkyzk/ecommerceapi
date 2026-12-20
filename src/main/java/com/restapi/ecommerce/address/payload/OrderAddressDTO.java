package com.restapi.ecommerce.address.payload;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class OrderAddressDTO {

	private String fullname;
	private String postalCode;
	private String prefecture;
	private String city;
	private String district;
	private String streetAddressLine1;
	private String streetAddressLine2;

}
