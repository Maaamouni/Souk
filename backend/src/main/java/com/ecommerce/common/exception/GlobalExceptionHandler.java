package com.ecommerce.common.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.ecommerce.common.response.ErrorResponse;

/** Point unique de conversion des exceptions en réponses {@link ErrorResponse}. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ApiException.class)
	ResponseEntity<Object> handleApi(ApiException ex, WebRequest request) {
		return build(ex.getStatus(), ex.getCode(), ex.getMessage(), Map.of(), request);
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<Object> handleAuthentication(AuthenticationException ex, WebRequest request) {
		return build(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Connexion requise ou session expirée.", Map.of(),
				request);
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
		return build(HttpStatus.FORBIDDEN, "FORBIDDEN", "Vous n'avez pas accès à cette ressource.", Map.of(), request);
	}

	/** Filet de sécurité quand une contrainte SQL détecte un conflit entre deux requêtes simultanées. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	ResponseEntity<Object> handleIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		log.warn("Contrainte SQL violée", ex);
		return build(HttpStatus.CONFLICT, "DATA_CONFLICT", "Cette opération entre en conflit avec des données existantes.",
				Map.of(), request);
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
		log.error("Erreur inattendue", ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Une erreur inattendue est survenue.", Map.of(),
				request);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return build(status, "VALIDATION_ERROR", "Certains champs sont invalides.", fieldErrors, request);
	}

	/** Erreurs levées par Spring MVC : JSON illisible, paramètre mal typé, route inconnue... */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		String message = status.value() == 404 ? "Ressource introuvable." : "Requête invalide.";
		return build(status, "INVALID_REQUEST", message, Map.of(), request);
	}

	private ResponseEntity<Object> build(HttpStatusCode status, String code, String message,
			Map<String, String> fieldErrors, WebRequest request) {
		String path = ((ServletWebRequest) request).getRequest().getRequestURI();
		return ResponseEntity.status(status)
				.body(new ErrorResponse(LocalDateTime.now(), status.value(), code, message, path, fieldErrors));
	}
}
