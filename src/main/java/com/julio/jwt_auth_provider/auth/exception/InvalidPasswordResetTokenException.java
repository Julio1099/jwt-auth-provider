package com.julio.jwt_auth_provider.auth.exception;

public class InvalidPasswordResetTokenException extends RuntimeException {

	public InvalidPasswordResetTokenException() {
		super("Password reset token is invalid or expired");
	}
}
