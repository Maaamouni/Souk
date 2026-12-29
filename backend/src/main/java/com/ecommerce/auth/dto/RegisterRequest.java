package com.ecommerce.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Aucun champ « rôle » : une inscription crée toujours un client. */
public record RegisterRequest(
		@NotBlank(message = "Le prénom est obligatoire") @Size(max = 80, message = "80 caractères maximum") String firstName,
		@NotBlank(message = "Le nom est obligatoire") @Size(max = 80, message = "80 caractères maximum") String lastName,
		@NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 190, message = "190 caractères maximum") String email,
		@NotBlank(message = "Le mot de passe est obligatoire") @Size(min = 8, message = "8 caractères minimum") String password,
		@NotBlank(message = "La confirmation est obligatoire") String passwordConfirmation) {
}
