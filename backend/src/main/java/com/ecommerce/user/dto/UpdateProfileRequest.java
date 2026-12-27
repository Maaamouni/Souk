package com.ecommerce.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ni l'email ni le rôle ne sont modifiables ici. 
 * data trnsfert objects entre front et back, il faut pas exposer le mdp, mail .. d user
*/
public record UpdateProfileRequest(
		@NotBlank(message = "Le prénom est obligatoire") @Size(max = 80, message = "80 caractères maximum") String firstName,
		@NotBlank(message = "Le nom est obligatoire") @Size(max = 80, message = "80 caractères maximum") String lastName) {
}
