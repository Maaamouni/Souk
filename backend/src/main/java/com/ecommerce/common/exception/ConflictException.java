package com.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

/** Règle métier violée : stock insuffisant, limite atteinte, transition interdite... */
public class ConflictException extends ApiException {

	public ConflictException(String code, String message) {
		super(HttpStatus.CONFLICT, code, message);
	}
}
