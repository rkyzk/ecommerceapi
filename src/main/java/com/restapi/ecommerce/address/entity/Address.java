package com.restapi.ecommerce.address.entity;

import java.time.LocalDateTime;

import com.restapi.ecommerce.auth.entity.User;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@NoArgsConstructor
@Table(name = "addresses")
@Setter
@Getter
@ToString
public class Address {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long addressId;

	@NotBlank
	@Size(min = 2, max = 30)
	private String fullname;

	private boolean defaultAddressFlg;

	private boolean shippingAddr;

	@NotBlank
	@Size(min = 2)
	private String postalCode;

	@NotBlank
	@Size(min = 2)
	private String prefecture;

	@NotBlank
	@Size(min = 2)
	private String city;

	@NotBlank
	@Size(min = 2)
	private String district;

	@NotBlank
	@Size(min = 2)
	private String streetAddressLine1;

	private String streetAddressLine2;

	@ToString.Exclude
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	private LocalDateTime lastModifiedAt;
	private LocalDateTime deletedAt;

	public Address(User user, String fullname, Boolean defaultAddressFlg,
			Boolean shippingAddr, String postalCode, String prefecture,
			String city, String district, String streetAddressLine1,
			String streetAddressLine2) {

		this.user= user;
		this.fullname = fullname;
		this.defaultAddressFlg = defaultAddressFlg;
		this.shippingAddr = shippingAddr;
		this.postalCode = postalCode;
		this.prefecture = prefecture;
		this.city = city;
		this.district = district;
		this.streetAddressLine1 = streetAddressLine1;
		this.streetAddressLine2 = streetAddressLine2;
	}
}
