package com.julio.jwt_auth_provider.auth.exception;

public class EmailAlreadyInUseException extends RuntimeException {

	public EmailAlreadyInUseException() {
		super("Email is already registered");
	}
}
