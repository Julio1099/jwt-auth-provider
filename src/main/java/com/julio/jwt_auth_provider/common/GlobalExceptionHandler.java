package com.julio.jwt_auth_provider.common;

import com.julio.jwt_auth_provider.auth.exception.EmailAlreadyInUseException;
import com.julio.jwt_auth_provider.auth.exception.InvalidCredentialsException;
import com.julio.jwt_auth_provider.auth.exception.InvalidPasswordResetTokenException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
		Map<String, String> validationErrors = new LinkedHashMap<>();
		exception.getBindingResult().getFieldErrors()
				.forEach(error -> validationErrors.put(error.getField(), error.getDefaultMessage()));

		ApiError apiError = ApiError.withValidationErrors(
				HttpStatus.BAD_REQUEST,
				"Request validation failed",
				request,
				validationErrors
		);

		return ResponseEntity.badRequest().body(apiError);
	}

	@ExceptionHandler(EmailAlreadyInUseException.class)
	public ResponseEntity<ApiError> handleEmailAlreadyInUse(
			EmailAlreadyInUseException exception,
			HttpServletRequest request
	) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(ApiError.of(HttpStatus.CONFLICT, exception.getMessage(), request));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiError> handleInvalidCredentials(
			InvalidCredentialsException exception,
			HttpServletRequest request
	) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ApiError.of(HttpStatus.UNAUTHORIZED, exception.getMessage(), request));
	}

	@ExceptionHandler(InvalidPasswordResetTokenException.class)
	public ResponseEntity<ApiError> handleInvalidPasswordResetToken(
			InvalidPasswordResetTokenException exception,
			HttpServletRequest request
	) {
		return ResponseEntity.badRequest()
				.body(ApiError.of(HttpStatus.BAD_REQUEST, exception.getMessage(), request));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> handleDataIntegrity(HttpServletRequest request) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(ApiError.of(HttpStatus.CONFLICT, "Request conflicts with persisted data", request));
	}
}
