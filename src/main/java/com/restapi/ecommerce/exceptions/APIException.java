package com.restapi.ecommerce.exceptions;

import java.util.List;

/**
 * APIException class
 */
public class APIException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	private List<String> messages;
	 
	public APIException() {
	}
	 
	public APIException(List<String> messages) {
		this.messages = messages;
	}
}
