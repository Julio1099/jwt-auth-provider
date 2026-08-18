package com.julio.jwt_auth_provider.auth.dto;

import com.julio.jwt_auth_provider.user.dto.UserResponse;

import java.time.Instant;

public record AuthResponse(
		String accessToken,
		String tokenType,
		Instant expiresAt,
		UserResponse user
) {
}
