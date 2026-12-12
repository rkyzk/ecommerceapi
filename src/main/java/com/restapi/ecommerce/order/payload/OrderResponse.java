package com.restapi.ecommerce.order.payload;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
	private List<OrderDTO> content;
	private Integer PageNumber;
	private Integer PageSize;
	private Long totalElements;
	private Integer totalPages;
	private boolean lastPage;
}
