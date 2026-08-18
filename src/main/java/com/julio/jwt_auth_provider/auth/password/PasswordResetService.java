package com.julio.jwt_auth_provider.auth.password;

import com.julio.jwt_auth_provider.auth.dto.ForgotPasswordRequest;
import com.julio.jwt_auth_provider.auth.dto.MessageResponse;
import com.julio.jwt_auth_provider.auth.dto.ResetPasswordRequest;
import com.julio.jwt_auth_provider.auth.exception.InvalidPasswordResetTokenException;
import com.julio.jwt_auth_provider.mail.EmailService;
import com.julio.jwt_auth_provider.user.User;
import com.julio.jwt_auth_provider.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

	private static final MessageResponse RESET_REQUEST_RESPONSE = new MessageResponse(
			"If this email is registered, password reset instructions were sent"
	);
	private static final MessageResponse PASSWORD_RESET_RESPONSE = new MessageResponse("Password updated successfully");

	private final UserRepository userRepository;
	private final PasswordResetTokenRepository tokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final PasswordResetProperties properties;
	private final EmailService emailService;
	private final SecureRandom secureRandom;
	private final Clock clock;

	public PasswordResetService(
			UserRepository userRepository,
			PasswordResetTokenRepository tokenRepository,
			PasswordEncoder passwordEncoder,
			PasswordResetProperties properties,
			EmailService emailService,
			Clock clock
	) {
		this.userRepository = userRepository;
		this.tokenRepository = tokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
		this.emailService = emailService;
		this.secureRandom = new SecureRandom();
		this.clock = clock;
	}

	@Transactional
	public MessageResponse requestPasswordReset(ForgotPasswordRequest request) {
		userRepository.findByEmail(normalizeEmail(request.email()))
				.ifPresent(this::createAndSendResetToken);

		return RESET_REQUEST_RESPONSE;
	}

	@Transactional
	public MessageResponse resetPassword(ResetPasswordRequest request) {
		Instant now = clock.instant();
		PasswordResetToken resetToken = tokenRepository.findByTokenHash(hashToken(request.token()))
				.orElseThrow(InvalidPasswordResetTokenException::new);

		if (resetToken.isUsed() || resetToken.isExpired(now)) {
			throw new InvalidPasswordResetTokenException();
		}

		User user = resetToken.getUser();
		user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		resetToken.markUsed(now);

		return PASSWORD_RESET_RESPONSE;
	}

	private void createAndSendResetToken(User user) {
		Instant now = clock.instant();
		tokenRepository.revokeActiveTokens(user, now);

		String rawToken = generateRawToken();
		PasswordResetToken token = new PasswordResetToken(
				user,
				hashToken(rawToken),
				now.plus(properties.getTokenExpiration())
		);
		tokenRepository.save(token);
		emailService.sendPasswordReset(user, rawToken);
	}

	private String generateRawToken() {
		byte[] bytes = new byte[32];
		secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private String hashToken(String token) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available", exception);
		}
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase();
	}
}
