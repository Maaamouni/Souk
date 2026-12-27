package com.ecommerce;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EcommerceApplication {

	/** Les dates (LocalDateTime) sont exprimées à l'heure de la boutique, quel que soit le serveur. */
	private static final String SHOP_TIME_ZONE = "Africa/Casablanca";

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(SHOP_TIME_ZONE));
		SpringApplication.run(EcommerceApplication.class, args);
	}
}
