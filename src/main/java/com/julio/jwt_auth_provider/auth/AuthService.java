package com.julio.jwt_auth_provider.auth;

import com.julio.jwt_auth_provider.auth.dto.AuthResponse;
import com.julio.jwt_auth_provider.auth.dto.LoginRequest;
import com.julio.jwt_auth_provider.auth.dto.RegisterRequest;
import com.julio.jwt_auth_provider.auth.exception.EmailAlreadyInUseException;
import com.julio.jwt_auth_provider.auth.exception.InvalidCredentialsException;
import com.julio.jwt_auth_provider.security.JwtService;
import com.julio.jwt_auth_provider.security.JwtToken;
import com.julio.jwt_auth_provider.user.User;
import com.julio.jwt_auth_provider.user.UserRepository;
import com.julio.jwt_auth_provider.user.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private static final String TOKEN_TYPE = "Bearer";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmail(email)) {
			throw new EmailAlreadyInUseException();
		}

		User user = new User(request.name().trim(), email, passwordEncoder.encode(request.password()));
		User savedUser = userRepository.save(user);
		return createAuthResponse(savedUser);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(normalizeEmail(request.email()))
				.orElseThrow(InvalidCredentialsException::new);

		if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new InvalidCredentialsException();
		}

		return createAuthResponse(user);
	}

	public UserResponse currentUser(AppUserDetails principal) {
		return UserResponse.from(principal.getUser());
	}

	private AuthResponse createAuthResponse(User user) {
		JwtToken token = jwtService.generateAccessToken(user);
		return new AuthResponse(token.value(), TOKEN_TYPE, token.expiresAt(), UserResponse.from(user));
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase();
	}
}
