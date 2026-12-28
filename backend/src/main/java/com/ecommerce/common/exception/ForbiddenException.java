package com.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

/** Action interdite pour ce compte. */
public class ForbiddenException extends ApiException {

	public ForbiddenException(String code, String message) {
		super(HttpStatus.FORBIDDEN, code, message);
	}
}
