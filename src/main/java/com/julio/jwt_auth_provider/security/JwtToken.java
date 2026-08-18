package com.julio.jwt_auth_provider.security;

import java.time.Instant;

public record JwtToken(String value, Instant expiresAt) {
}
