package com.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

/** Donnée invalide que la validation des DTO ne peut pas détecter. */
public class BadRequestException extends ApiException {

	public BadRequestException(String code, String message) {
		super(HttpStatus.BAD_REQUEST, code, message);
	}
}
