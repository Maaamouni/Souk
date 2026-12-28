package com.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

/** Identifiants incorrects. */
public class UnauthorizedException extends ApiException {

	public UnauthorizedException(String code, String message) {
		super(HttpStatus.UNAUTHORIZED, code, message);
	}
}
