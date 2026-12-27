package com.ecommerce.order.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

/** Références du type CMD-20261227-7KQ2MX, sans caractères ambigus (0/O, 1/I). */
@Component
public class OrderReferenceGenerator {

	private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
	private static final int RANDOM_LENGTH = 6;

	private final SecureRandom random = new SecureRandom();

	public String next() {
		StringBuilder reference = new StringBuilder("CMD-")
				.append(LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)).append('-');
		for (int i = 0; i < RANDOM_LENGTH; i++) {
			reference.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
		}
		return reference.toString();
	}
}
