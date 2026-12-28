package com.ecommerce.common.dto;

import jakarta.validation.constraints.NotNull;

/** Activation ou désactivation d'un produit ou d'un compte client. */
public record ActiveRequest(@NotNull(message = "L'état est obligatoire") Boolean active) {
}
