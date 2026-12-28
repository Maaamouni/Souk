package com.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

/** Ressource absente, ou appartenant à un autre client (on ne révèle pas son existence). */
public class NotFoundException extends ApiException {

	public NotFoundException(String message) {
		super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
	}
}
