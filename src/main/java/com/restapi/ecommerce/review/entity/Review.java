package com.restapi.ecommerce.review.entity;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.restapi.ecommerce.auth.entity.User;
import com.restapi.ecommerce.order.entity.Order;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@Table(name = "reviews",
		uniqueConstraints = {
	    @UniqueConstraint(columnNames = "order_id")
        })
@ToString
public class Review {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ToString.Exclude
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@OneToOne
	@JoinColumn(name = "order_id")
	@JsonIgnore
	private Order order;

	@NotBlank
	@Size(max = 250)
	private String reviewContent;

	@Max(5)
	private byte stars;

	private String displayName;
	private Instant createdAt;
	private Instant updatedAt;
	private boolean publicizeFlg;
	private String imagePath;
}
