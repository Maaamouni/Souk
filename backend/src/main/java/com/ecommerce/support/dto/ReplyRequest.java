package com.ecommerce.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(
		@NotBlank(message = "Le message est obligatoire") @Size(max = 5000, message = "5000 caractères maximum") String message) {
}
