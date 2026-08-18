package com.julio.jwt_auth_provider.auth;

import com.julio.jwt_auth_provider.auth.dto.AuthResponse;
import com.julio.jwt_auth_provider.auth.dto.ForgotPasswordRequest;
import com.julio.jwt_auth_provider.auth.dto.LoginRequest;
import com.julio.jwt_auth_provider.auth.dto.MessageResponse;
import com.julio.jwt_auth_provider.auth.dto.RegisterRequest;
import com.julio.jwt_auth_provider.auth.dto.ResetPasswordRequest;
import com.julio.jwt_auth_provider.auth.password.PasswordResetService;
import com.julio.jwt_auth_provider.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Authentication")
public class AuthController {

	private final AuthService authService;
	private final PasswordResetService passwordResetService;

	public AuthController(AuthService authService, PasswordResetService passwordResetService) {
		this.authService = authService;
		this.passwordResetService = passwordResetService;
	}

	@PostMapping("/auth/register")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Register a user and return a JWT")
	@SecurityRequirements
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@PostMapping("/auth/login")
	@Operation(summary = "Authenticate a user and return a JWT")
	@SecurityRequirements
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@PostMapping("/auth/forgot-password")
	@Operation(summary = "Send password reset instructions if the email exists")
	@SecurityRequirements
	public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
		return passwordResetService.requestPasswordReset(request);
	}

	@PostMapping("/auth/reset-password")
	@Operation(summary = "Reset a password using a valid reset token")
	@SecurityRequirements
	public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
		return passwordResetService.resetPassword(request);
	}

	@GetMapping("/me")
	@Operation(summary = "Return the authenticated user profile")
	public UserResponse me(@AuthenticationPrincipal AppUserDetails principal) {
		return authService.currentUser(principal);
	}
}
