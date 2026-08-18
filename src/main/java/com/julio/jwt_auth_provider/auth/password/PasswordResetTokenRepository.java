package com.julio.jwt_auth_provider.auth.password;

import com.julio.jwt_auth_provider.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

	Optional<PasswordResetToken> findByTokenHash(String tokenHash);

	@Modifying
	@Query("update PasswordResetToken token set token.usedAt = :usedAt where token.user = :user and token.usedAt is null")
	void revokeActiveTokens(@Param("user") User user, @Param("usedAt") Instant usedAt);
}
